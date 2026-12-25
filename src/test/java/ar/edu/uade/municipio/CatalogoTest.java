package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CatalogoTest extends ApiTest {

    @Test
    void listaRubrosDesperfectosYSitios() {
        App.Autenticacion ana = vecino(tokenDe(ANA));

        assertThat(lista(put("/rubro/todos", ana), App.Sector.class))
                .extracting(r -> r.idRubro + " " + r.descripcion)
                .containsExactly("1 Alumbrado público", "2 Calles y veredas");
        assertThat(lista(put("/desperfecto/todos", ana), App.Desperfecto.class))
                .extracting(d -> d.idDesperfecto + " " + d.idRubro + " " + d.descripcion)
                .containsExactly("1 1 Farola apagada", "2 2 Bache en la calzada");

        Respuesta respuesta = put("/sitio/todos", ana);
        // La app declara apertura y cierre como LocalTime: un texto la rompería
        assertThat(respuesta.texto()).doesNotContain("apertura", "cierre", "null");
        assertThat(lista(respuesta, App.Sitio.class)).hasSize(2).allSatisfy(sitio -> {
            assertThat(sitio.idSitio).isPositive();
            assertThat(sitio.descripcion).isNotBlank();
            assertThat(sitio.latitud).isNotNull();
            assertThat(sitio.longitud).isNotNull();
        });
        assertThat(put("/sitio/todos", empleado(tokenDe(VIAL))).estado()).isEqualTo(200);
    }

    @Test
    void sitios() {
        String ana = tokenDe(ANA);

        assertThat(leer(get("/sitio/particular/1", ana), App.Sitio.class).descripcion).isEqualTo("Plaza Mayor");
        assertThat(get("/sitio/particular/99", ana).estado()).isEqualTo(404);
        for (App.Sitio invalido : new App.Sitio[] {
                new App.Sitio(new BigDecimal("91"), BigDecimal.ONE, "Lejos"),
                new App.Sitio(BigDecimal.ONE, null, "Sin longitud"),
                new App.Sitio(BigDecimal.ONE, BigDecimal.ONE, " ")}) {
            assertThat(post("/sitio/nuevo", new App.AutenticacionSitio(vecino(ana), invalido)).estado())
                    .isEqualTo(400);
        }
    }

    @Test
    void aceptaElTokenDePushSinGuardarlo() {
        Respuesta respuesta = post("/notificacion/token", new App.DocumentoToken(ANA, "token-de-firebase"));

        assertThat(respuesta.estado()).isEqualTo(204);
        assertThat(respuesta.bytes()).isEmpty();
    }
}
