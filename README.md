# Mi Municipio — backend

> **In English:** REST API behind *Mi Municipio*, an Android app where residents report problems in public spaces, file complaints and browse local businesses and services, and municipal employees follow the reports of their department. Spring Boot 4 on PostgreSQL with JWT authentication. The original 2024 backend was lost; this one was rebuilt with AI in December 2026 from what the app expects of each endpoint, so it may differ from the original in anything the app does not show. `docker compose up` starts it with demo data.

Es el servidor de **Mi Municipio**, una app Android para que los vecinos avisen de problemas en la vía pública (reclamos), denuncien a otros vecinos o a comercios y conozcan comercios, profesionales y publicaciones de la zona. Los empleados municipales ven los reclamos de su sector y también se puede entrar como invitado.

| Repositorio | Contenido |
| --- | --- |
| [municipio-frontend](https://github.com/matiasfelau/municipio-frontend) | La app Android |
| [municipio-backend](https://github.com/matiasfelau/municipio-backend) | Este servidor |

> El backend original de 2024 se perdió. Esta versión fue reconstruida con IA en diciembre de 2026 a partir de lo que la app espera de cada endpoint, así que puede diferir del original en lo que la app no muestra.

## Arquitectura

```mermaid
flowchart LR
    app[App Android] -- "HTTP y JSON" --> controller
    subgraph backend["Backend (Spring Boot)"]
        controller --> service --> repository
    end
    repository --> db[(PostgreSQL)]
    service --> archivos[/Adjuntos en disco/]
    service -- SMTP --> correo[Mailpit]
```

- Java 17, Spring Boot 4, Spring Security (JWT propio, contraseñas con BCrypt).
- PostgreSQL con migraciones de Flyway.
- Los errores salen como `application/problem+json`.

## Cómo levantarlo

Hace falta Docker.

```bash
cp .env.example .env    # completar JWT_SECRET (32 caracteres o más) y POSTGRES_PASSWORD
docker compose up --build --wait
```

- API: <http://localhost:8080>. La app, en el emulador de Android, llega a ese mismo puerto como `10.0.2.2:8080`.
- Correos que manda el backend (las contraseñas generadas): <http://localhost:8025>.

Los puertos se publican solo en `127.0.0.1`. `docker compose down` detiene todo y `docker compose down -v` además borra la base y los adjuntos.

### Usuarios de demostración

El compose carga datos ficticios ambientados en Palma de Mallorca. La contraseña de las tres cuentas es `demo1234`.

| Quién | Cómo ingresa en la app |
| --- | --- |
| Vecina con cuenta | DNI `30111222` |
| Empleado de Alumbrado público | Legajo `1001` |
| Empleado de Calles y veredas | Legajo `1002` |

Para probar el registro hay personas en el padrón sin cuenta: DNI `32333444`, DNI `33444555` o pasaporte `AAA123456`. La contraseña llega a Mailpit.

## API

`P`: pública. Las demás requieren el token que devuelve el ingreso, en la cabecera `Authorization: Bearer` o, donde la app lo manda así, en el cuerpo (`autenticacion.token`).

| Recurso | Endpoints |
| --- | --- |
| Vecinos | `POST /vecino/registro` P · `POST /vecino/ingreso` P · `PUT /vecino/recuperacion` P · `GET /vecino/confirmar-primer-ingreso/{documento}` · `PUT /vecino/primer-ingreso` · `GET /vecino/perfil/{documento}` |
| Empleados | `POST /empleado/ingreso` P · `GET /empleado/perfil/{legajo}` |
| Reclamos | `PUT /reclamo/todos/{pagina}` · `PUT /reclamo/cantidadPaginas` · `PUT /reclamo/particular/{id}` · `POST /reclamo/nuevo` · `POST /reclamo/subirImagenes/{id}` · `GET /reclamo/fotos/{id}` · `GET /reclamo/movimientos/{id}` |
| Denuncias | `PUT /denuncia/todos/{pagina}` · `PUT /denuncia/cantidadPaginas` · `PUT /denuncia/particular/{id}` · `POST /denuncia/nueva-denuncia-vecino` · `POST /denuncia/nueva-denuncia-comercio` · `GET /denuncia/denunciado/{id}` · `GET /denuncia/fotos/{id}` · `GET /denuncia/movimientos/{id}` |
| Comercios | `PUT /comercio/todos/{pagina}` · `PUT /comercio/cantidadPaginas` · `PUT /comercio/particular/{id}` · `PUT /comercio/propios/{documento}` · `POST /comercio/nuevo` · `GET /comercio/fotos/{id}` |
| Profesionales | `PUT /profesionales/todos/{pagina}` P · `PUT /profesionales/cantidad-paginas` P · `POST /profesionales/nuevo` |
| Publicaciones | `PUT /publicaciones/{pagina}` P · `PUT /publicaciones/cantidadPaginas` P · `POST /publicaciones/nuevaPublicacion` |
| Catálogos | `PUT /rubro/todos` · `PUT /desperfecto/todos` · `PUT /sitio/todos` · `GET /sitio/particular/{id}` · `POST /sitio/nuevo` |
| Otros | `POST /notificacion/token` P · `GET /archivos/{nombre}` P · `GET /actuator/health` P |

Varias consultas usan `PUT` porque así las hace la app. Las listas vienen de a 10, desde la página 1 y con lo más nuevo primero.

Reglas principales:

- Solo puede registrarse quien figura en el padrón.
- Un empleado ve únicamente los reclamos de su sector y no accede a las denuncias.
- Cada vecino ve solo sus denuncias, y publica solo en nombre de sus comercios.
- Los adjuntos pueden ser JPG, PNG, GIF o PDF, de hasta 10 MB cada uno y 50 MB por pedido. En las denuncias se admite cualquier otro archivo, que solo se puede descargar.

## Pruebas

Hacen falta Java 17 o superior y Docker (las pruebas levantan un PostgreSQL con Testcontainers).

```bash
./mvnw verify
```

Además hay una prueba de humo que recorre el compose recién creado:

```bash
docker compose down -v && docker compose up --build --wait && ./scripts/humo.sh
```

## Limitaciones

- No hay notificaciones push: haría falta una cuenta de servicio de Firebase. El backend acepta el token del dispositivo y no lo guarda.
- No hay pantalla ni endpoint para cambiar el estado de un reclamo o una denuncia, ni para administrar el padrón, los empleados o los catálogos.
- Las URL de los adjuntos son públicas, aunque no se pueden adivinar.
- La app abre los PDF con el visor de Google, así que solo se ven si el servidor es accesible desde internet.
- No hay límite de intentos de ingreso ni largo mínimo de contraseña.
- Cambiar la contraseña no invalida los tokens ya emitidos, que vencen a las 24 horas.
- Está pensado para correr en local: sin HTTPS y con un servidor de correo de prueba.
