#!/usr/bin/env bash
# Prueba de humo del docker compose recién creado (la base vacía de usuarios nuevos):
#   docker compose down -v && docker compose up --build --wait && ./scripts/humo.sh
set -euo pipefail

API=${API:-http://localhost:8080}
MAILPIT=${MAILPIT:-http://localhost:8025}
# Alguien del padrón de demostración que todavía no tiene cuenta
DOCUMENTO=DNI31222333
EMAIL=humo@example.com

trabajo=$(mktemp -d)
trap 'rm -rf "$trabajo"' EXIT

# pedir <código esperado> <argumentos de curl>: deja el cuerpo en $respuesta
pedir() {
    local esperado=$1 codigo
    shift
    codigo=$(curl -sS -o "$trabajo/respuesta" -w '%{http_code}' "$@")
    respuesta=$(cat "$trabajo/respuesta")
    if [ "$codigo" != "$esperado" ]; then
        echo "FALLÓ: se esperaba $esperado y llegó $codigo: $respuesta" >&2
        exit 1
    fi
}

campo() {
    printf '%s' "$respuesta" | sed -n "s/.*\"$1\":\"\{0,1\}\([^\",}]*\).*/\1/p"
}

json=(-H 'Content-Type: application/json')
credencial() {
    printf '{"documento":"%s","password":"%s","email":"%s"}' "$DOCUMENTO" "$1" "$2"
}

echo "registro"
pedir 201 "${json[@]}" -d "$(credencial '' "$EMAIL")" "$API/vecino/registro"

echo "contraseña recibida por correo"
generada=$(curl -sSf "$MAILPIT/view/latest.txt" | tr -d '\r' | sed -n 's/^Contraseña: //p')
[ -n "$generada" ] || { echo "FALLÓ: el correo no trae la contraseña" >&2; exit 1; }

echo "ingreso"
pedir 200 "${json[@]}" -d "$(credencial "$generada" '')" "$API/vecino/ingreso"
auth=(-H "Authorization: Bearer $(campo token)")

echo "primer ingreso y cambio de contraseña"
pedir 200 "${auth[@]}" "$API/vecino/confirmar-primer-ingreso/$DOCUMENTO"
pedir 200 -X PUT "${auth[@]}" "${json[@]}" -d "$(credencial humo-12345 '')" "$API/vecino/primer-ingreso"
pedir 400 "${auth[@]}" "$API/vecino/confirmar-primer-ingreso/$DOCUMENTO"
pedir 200 "${json[@]}" -d "$(credencial humo-12345 '')" "$API/vecino/ingreso"
token=$(campo token)
auth=(-H "Authorization: Bearer $token")
autenticacion="{\"tipo\":\"Vecino\",\"token\":\"$token\"}"

echo "sitio y reclamo"
pedir 201 "${json[@]}" "$API/sitio/nuevo" \
    -d "{\"autenticacion\":$autenticacion,\"sitio\":{\"latitud\":39.5714,\"longitud\":2.6505,\"descripcion\":\"Humo\"}}"
sitio=$respuesta
pedir 201 "${json[@]}" "$API/reclamo/nuevo" \
    -d "{\"autenticacion\":$autenticacion,\"reclamo\":{\"descripcion\":\"Humo\",\"estado\":\"Nuevo\",\"documento\":\"$DOCUMENTO\",\"idSitio\":$sitio,\"idDesperfecto\":1}}"
reclamo=$(campo idReclamo)

echo "imagen: subida y descarga"
printf '\xff\xd8\xff\xe0humo' > "$trabajo/foto.jpg"
(cd "$trabajo" && curl -sSf -o /dev/null "${auth[@]}" -F images=@foto.jpg "$API/reclamo/subirImagenes/$reclamo")
pedir 200 "${auth[@]}" "$API/reclamo/fotos/$reclamo"
url=$(printf '%s' "$respuesta" | sed -n 's/^\["\([^"]*\)".*/\1/p')
curl -sSf -o "$trabajo/descarga" "$url"
cmp "$trabajo/foto.jpg" "$trabajo/descarga"

echo "la denuncia de otra persona no se puede ver"
pedir 403 "${auth[@]}" "$API/denuncia/denunciado/1"

echo "OK"
