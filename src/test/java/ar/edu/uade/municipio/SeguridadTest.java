package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import ar.edu.uade.municipio.security.Publico;

class SeguridadTest extends ApiTest {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping mapeos;

    private record Endpoint(String metodo, String ruta, boolean publico) {
    }

    private List<Endpoint> endpoints() {
        List<Endpoint> endpoints = new ArrayList<>();
        mapeos.getHandlerMethods().forEach((mapeo, metodo) -> {
            Set<RequestMethod> verbos = mapeo.getMethodsCondition().getMethods();
            for (String ruta : mapeo.getPatternValues()) {
                for (RequestMethod verbo : verbos.isEmpty() ? Set.of(RequestMethod.GET) : verbos) {
                    endpoints.add(new Endpoint(verbo.name(), ruta, metodo.hasMethodAnnotation(Publico.class)));
                }
            }
        });
        return endpoints;
    }

    @Test
    void losPublicosSonExactamenteEstos() {
        Set<String> publicos = new TreeSet<>();
        endpoints().stream().filter(Endpoint::publico).forEach(e -> publicos.add(e.metodo() + " " + e.ruta()));

        assertThat(publicos).containsExactlyInAnyOrder(
                "POST /vecino/registro",
                "POST /vecino/ingreso",
                "PUT /vecino/recuperacion",
                "POST /empleado/ingreso",
                "PUT /profesionales/todos/{pagina}",
                "PUT /profesionales/cantidad-paginas",
                "PUT /publicaciones/{pagina}",
                "PUT /publicaciones/cantidadPaginas",
                "POST /notificacion/token",
                "GET /archivos/{nombre}");
    }

    @Test
    void todoLoNoPublicoExigeUnTokenVigenteEnLaCabeceraOEnElCuerpo() {
        Instant ayer = Instant.now().minus(2, ChronoUnit.DAYS);
        String vencido = firmar(SECRETO, "municipio-backend", ayer, ayer.plus(24, ChronoUnit.HOURS));
        String valido = tokenDe(ANA);
        String adulterado = valido.substring(0, valido.length() - 4) + (valido.endsWith("AAAA") ? "BBBB" : "AAAA");

        List<Endpoint> protegidos = endpoints().stream().filter(e -> !e.publico()).toList();
        assertThat(protegidos).hasSizeGreaterThan(30);

        for (Endpoint endpoint : protegidos) {
            String ruta = endpoint.ruta().replaceAll("\\{[^}]+}", "1");
            boolean conCuerpo = !endpoint.metodo().equals("GET");
            for (String token : new String[] {null, vencido, adulterado}) {
                Respuesta porCabecera = pedir(endpoint.metodo(), ruta, null, token);
                assertThat(porCabecera.estado()).as("%s %s", endpoint.metodo(), ruta).isEqualTo(401);
                assertThat(porCabecera.cabeceras().firstValue("Content-Type").orElse(""))
                        .startsWith("application/problem+json");
                if (conCuerpo && token != null) {
                    assertThat(pedir(endpoint.metodo(), ruta, vecino(token), null).estado())
                            .as("%s %s con el token en el cuerpo", endpoint.metodo(), ruta).isEqualTo(401);
                }
            }
        }
    }

    @Test
    void noAceptaTokensDeOtraClaveNiDeOtroEmisor() {
        Instant ahora = Instant.now();
        String otraClave = firmar("otra-clave-distinta-de-mas-de-32-bytes-de-largo", "municipio-backend", ahora,
                ahora.plusSeconds(3600));
        String otroEmisor = firmar(SECRETO, "otro-emisor", ahora, ahora.plusSeconds(3600));

        assertThat(put("/rubro/todos", vecino(otraClave)).estado()).isEqualTo(401);
        assertThat(put("/rubro/todos", vecino(otroEmisor)).estado()).isEqualTo(401);
    }

    @Test
    void unEndpointPublicoIgnoraUnTokenQueNoSirve() {
        assertThat(put("/publicaciones/1", vecino("no-es-un-token")).estado()).isEqualTo(200);
        assertThat(pedir("PUT", "/profesionales/todos/1", null, "tampoco").estado()).isEqualTo(200);
        assertThat(put("/publicaciones/1", new App.Autenticacion(null, "Invitado")).estado()).isEqualTo(200);
    }

    @Test
    void elRolSaleDelTokenYNoDelTipoQueMandaLaApp() {
        String empleado = tokenDe(ELECTRICISTA);

        assertThat(put("/denuncia/cantidadPaginas", new App.Autenticacion(empleado, "Vecino")).estado())
                .isEqualTo(403);
        assertThat(put("/denuncia/cantidadPaginas", new App.Autenticacion(tokenDe(ANA), "EMPLEADO")).estado())
                .isEqualTo(200);
    }

    @Test
    void deActuatorSoloSeVeLaSalud() {
        assertThat(get("/actuator/health", null).texto()).contains("UP");
        assertThat(get("/actuator/env", null).estado()).isEqualTo(401);
        assertThat(get("/actuator/env", tokenDe(ANA)).estado()).isEqualTo(404);
    }

    @Test
    void noHabilitaCors() {
        Respuesta preflight = enviar(HttpRequest.newBuilder(URI.create(url("/publicaciones/1")))
                .header("Origin", "https://otro-sitio.example")
                .header("Access-Control-Request-Method", "PUT")
                .method("OPTIONS", BodyPublishers.noBody()));

        assertThat(preflight.cabeceras().firstValue("Access-Control-Allow-Origin")).isEmpty();
    }

    @Test
    void limitaElTamanoDeLosPedidosPublicos() {
        var enorme = new App.CredencialVecino(ANA, "x".repeat(70_000), "");

        assertThat(post("/vecino/ingreso", enorme).estado()).isEqualTo(413);
    }

    @Test
    void unCuerpoMalFormadoEsUnErrorDelCliente() {
        Respuesta respuesta = enviar(HttpRequest.newBuilder(URI.create(url("/vecino/ingreso")))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString("{esto no es json", StandardCharsets.UTF_8)));

        assertThat(respuesta.estado()).isEqualTo(400);
        assertThat(respuesta.texto()).doesNotContain("Exception");
    }

    private static String firmar(String secreto, String emisor, Instant emitido, Instant vence) {
        var clave = new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var datos = JwtClaimsSet.builder().issuer(emisor).audience(List.of("municipio-app")).subject(ANA)
                .issuedAt(emitido).expiresAt(vence).claim("rol", "VECINO").claim("documento", ANA).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                .getTokenValue();
    }
}
