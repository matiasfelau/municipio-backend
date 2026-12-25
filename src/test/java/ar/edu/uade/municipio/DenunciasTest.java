package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class DenunciasTest extends ApiTest {

    private App.Denuncia denunciarVecino(String token, String documento, List<String> adjuntos) {
        Respuesta respuesta = post("/denuncia/nueva-denuncia-vecino",
                new App.AutenticacionDenunciaVecino(vecino(token), new App.ContainerDenunciaVecino(
                        new App.Denuncia("Ruidos molestos", documento, adjuntos),
                        new App.VecinoDenunciado("Calle 1", "Carlos", "Soto"))));
        assertThat(respuesta.estado()).isEqualTo(200);
        return leer(respuesta, App.Denuncia.class);
    }

    private Respuesta denunciarComercio(String token, App.Denuncia denuncia) {
        return post("/denuncia/nueva-denuncia-comercio",
                new App.AutenticacionDenunciaComercio(vecino(token), new App.ContainerDenunciaComercio(
                        denuncia, new App.ComercioDenunciado("Bar Ruidoso", "Calle 2"))));
    }

    @Test
    void contraUnVecino() {
        String ana = tokenDe(ANA);

        App.Denuncia creada = denunciarVecino(ana, ANA, List.of());

        assertThat(creada.idDenuncia).isEqualTo(1);
        assertThat(creada.estado).isEqualTo("Nuevo");
        assertThat(creada.documento).isEqualTo(ANA);
        assertThat(creada.aceptarResponsabilidad).isTrue();
        assertThat(leer(put("/denuncia/particular/1", vecino(ana)), App.Denuncia.class).descripcion)
                .isEqualTo("Ruidos molestos");
        assertThat(leer(get("/denuncia/denunciado/1", ana), App.Denunciado.class).denunciado)
                .isEqualTo("Carlos Soto");
        assertThat(lista(get("/denuncia/fotos/1", ana), String.class)).isEmpty();
        assertThat(lista(get("/denuncia/movimientos/1", ana), App.MovimientoDenuncia.class))
                .singleElement().satisfies(movimiento -> {
                    assertThat(movimiento.idDenuncia).isEqualTo(1);
                    assertThat(movimiento.fecha).hasSizeGreaterThanOrEqualTo(10);
                });
    }

    @Test
    void contraUnComercioYSinDescripcion() {
        String ana = tokenDe(ANA);

        Respuesta respuesta = denunciarComercio(ana, new App.Denuncia("", ANA, null));

        assertThat(respuesta.estado()).isEqualTo(200);
        assertThat(leer(get("/denuncia/denunciado/1", ana), App.Denunciado.class).denunciado)
                .isEqualTo("Bar Ruidoso");
    }

    @Test
    void guardaLosAdjuntosEnBase64IgnorandoNulos() {
        String ana = tokenDe(ANA);

        denunciarVecino(ana, ANA, Arrays.asList(base64(JPG), null, base64(PDF), base64(TEXTO)));

        List<String> urls = lista(get("/denuncia/fotos/1", ana), String.class);
        assertThat(urls).hasSize(3);
        assertThat(urls.get(0)).endsWith(".jpg");
        assertThat(urls.get(1)).endsWith(".pdf");
        assertThat(urls.get(2)).endsWith(".bin");

        Respuesta otro = enviar(java.net.http.HttpRequest.newBuilder(java.net.URI.create(urls.get(2))));
        assertThat(otro.bytes()).isEqualTo(TEXTO);
        assertThat(otro.cabeceras().firstValue("Content-Disposition").orElse("")).startsWith("attachment");
        assertThat(otro.cabeceras().firstValue("X-Content-Type-Options")).contains("nosniff");
    }

    @Test
    void rechazaDatosInvalidos() {
        String ana = tokenDe(ANA);
        var sinResponsabilidad = new App.Denuncia("x", ANA, null);
        sinResponsabilidad.aceptarResponsabilidad = false;
        var base64Roto = new App.Denuncia("x", ANA, List.of("esto no es base64 %%%"));

        assertThat(denunciarComercio(ana, sinResponsabilidad).estado()).isEqualTo(400);
        assertThat(denunciarComercio(ana, base64Roto).estado()).isEqualTo(400);
        assertThat(denunciarComercio(ana, new App.Denuncia("x", BETO, null)).estado()).isEqualTo(403);
        assertThat(post("/denuncia/nueva-denuncia-vecino",
                new App.AutenticacionDenunciaVecino(vecino(ana), new App.ContainerDenunciaVecino(
                        new App.Denuncia("x", ANA, null), new App.VecinoDenunciado("Calle 1", "", "Soto"))))
                .estado()).isEqualTo(400);
        assertThat(leer(put("/denuncia/cantidadPaginas", vecino(ana)), Integer.class)).isZero();
    }

    @Test
    void cadaVecinoVeSoloLasSuyas() {
        String ana = tokenDe(ANA);
        String beto = tokenDe(BETO);
        IntStream.range(0, 11).forEach(i -> denunciarVecino(ana, ANA, null));
        denunciarVecino(beto, BETO, null);

        List<App.Denuncia> primera = lista(put("/denuncia/todos/1",
                new App.AutenticacionDenuncia(vecino(ana), ANA)), App.Denuncia.class);
        assertThat(primera).hasSize(10).extracting(d -> d.documento).containsOnly(ANA);
        assertThat(primera.get(0).idDenuncia).isEqualTo(11);
        assertThat(lista(put("/denuncia/todos/2", new App.AutenticacionDenuncia(vecino(ana), null)),
                App.Denuncia.class)).extracting(d -> d.idDenuncia).containsExactly(1);
        assertThat(leer(put("/denuncia/cantidadPaginas", vecino(ana)), Integer.class)).isEqualTo(2);
        assertThat(leer(put("/denuncia/cantidadPaginas", vecino(beto)), Integer.class)).isEqualTo(1);

        assertThat(put("/denuncia/todos/1", new App.AutenticacionDenuncia(vecino(beto), ANA)).estado())
                .isEqualTo(403);
        assertThat(put("/denuncia/particular/1", vecino(beto)).estado()).isEqualTo(403);
        assertThat(get("/denuncia/denunciado/1", beto).estado()).isEqualTo(403);
        assertThat(get("/denuncia/fotos/1", beto).estado()).isEqualTo(403);
        assertThat(get("/denuncia/movimientos/1", beto).estado()).isEqualTo(403);
        assertThat(put("/denuncia/particular/99", vecino(ana)).estado()).isEqualTo(404);
    }

    @Test
    void elEmpleadoNoEntraEnDenuncias() {
        String ana = tokenDe(ANA);
        denunciarVecino(ana, ANA, null);
        String empleado = tokenDe(ELECTRICISTA);

        assertThat(put("/denuncia/todos/1", new App.AutenticacionDenuncia(empleado(empleado), null)).estado())
                .isEqualTo(403);
        assertThat(put("/denuncia/cantidadPaginas", empleado(empleado)).estado()).isEqualTo(403);
        assertThat(put("/denuncia/particular/1", empleado(empleado)).estado()).isEqualTo(403);
        assertThat(denunciarComercio(empleado, new App.Denuncia("x", null, null)).estado()).isEqualTo(403);
        for (String ruta : new String[] {"denunciado", "fotos", "movimientos"}) {
            assertThat(get("/denuncia/" + ruta + "/1", empleado).estado()).isEqualTo(403);
        }
    }
}
