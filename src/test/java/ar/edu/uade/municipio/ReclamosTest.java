package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class ReclamosTest extends ApiTest {

    private static final int FAROLA = 1;
    private static final int BACHE = 2;

    private App.Reclamo crear(App.Autenticacion autenticacion, String documento, int desperfecto) {
        Respuesta respuesta = post("/reclamo/nuevo", new App.AutenticacionReclamo(autenticacion,
                new App.Reclamo("No anda", "Nuevo", documento, 1, desperfecto)));
        assertThat(respuesta.estado()).isEqualTo(201);
        return leer(respuesta, App.Reclamo.class);
    }

    private List<App.Reclamo> todos(App.Autenticacion autenticacion, String tipo, String dato, int pagina) {
        return lista(put("/reclamo/todos/" + pagina,
                new App.AutenticacionFiltro(autenticacion, new App.Filtro(tipo, dato))), App.Reclamo.class);
    }

    private int paginas(App.Autenticacion autenticacion, String tipo, String dato) {
        return leer(put("/reclamo/cantidadPaginas",
                new App.AutenticacionFiltro(autenticacion, new App.Filtro(tipo, dato))), Integer.class);
    }

    @Test
    void naceComoNuevoConSuPrimerMovimiento() {
        String ana = tokenDe(ANA);

        App.Reclamo reclamo = leer(post("/reclamo/nuevo", new App.AutenticacionReclamo(vecino(ana),
                new App.Reclamo("Farola apagada", "Resuelto", ANA, 2, FAROLA))), App.Reclamo.class);

        assertThat(reclamo.idReclamo).isEqualTo(1);
        assertThat(reclamo.estado).isEqualTo("Nuevo");
        assertThat(reclamo.documento).isEqualTo(ANA);
        assertThat(reclamo.idSitio).isEqualTo(2);
        assertThat(reclamo.idDesperfecto).isEqualTo(FAROLA);

        App.Reclamo leido = leer(put("/reclamo/particular/1", vecino(ana)), App.Reclamo.class);
        assertThat(leido.descripcion).isEqualTo("Farola apagada");

        List<App.MovimientoReclamo> movimientos =
                lista(get("/reclamo/movimientos/1", ana), App.MovimientoReclamo.class);
        assertThat(movimientos).singleElement().satisfies(movimiento -> {
            assertThat(movimiento.idReclamo).isEqualTo(1);
            assertThat(movimiento.idMovimiento).isPositive();
            assertThat(movimiento.responsable).isNotBlank();
            assertThat(movimiento.causa).isNotBlank();
            assertThat(movimiento.fecha).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2})?");
        });
    }

    @Test
    void elDocumentoEsElDelTokenYSiFaltaSeToma() {
        String ana = tokenDe(ANA);

        assertThat(post("/reclamo/nuevo", new App.AutenticacionReclamo(vecino(ana),
                new App.Reclamo("Ajeno", "Nuevo", BETO, 1, FAROLA))).estado()).isEqualTo(403);
        assertThat(crear(vecino(ana), null, FAROLA).documento).isEqualTo(ANA);
        assertThat(crear(empleado(tokenDe(VIAL)), null, BACHE).documento).isEqualTo("DNI55555555");
    }

    @Test
    void rechazaDatosQueNoExisten() {
        App.Autenticacion ana = vecino(tokenDe(ANA));

        for (App.Reclamo invalido : new App.Reclamo[] {
                new App.Reclamo("x", "Nuevo", ANA, 99, FAROLA),
                new App.Reclamo("x", "Nuevo", ANA, 1, 99),
                new App.Reclamo(" ", "Nuevo", ANA, 1, FAROLA)}) {
            assertThat(post("/reclamo/nuevo", new App.AutenticacionReclamo(ana, invalido)).estado()).isEqualTo(400);
        }
        assertThat(put("/reclamo/particular/99", ana).estado()).isEqualTo(404);
        assertThat(get("/reclamo/fotos/99", ana.token).estado()).isEqualTo(404);
        assertThat(get("/reclamo/movimientos/99", ana.token).estado()).isEqualTo(404);
    }

    @Test
    void paginaDeADiezLoMasNuevoPrimero() {
        App.Autenticacion ana = vecino(tokenDe(ANA));
        IntStream.range(0, 23).forEach(i -> crear(ana, ANA, FAROLA));

        assertThat(todos(ana, "", "", 1)).extracting(r -> r.idReclamo)
                .containsExactly(23, 22, 21, 20, 19, 18, 17, 16, 15, 14);
        assertThat(todos(ana, "", "", 3)).extracting(r -> r.idReclamo).containsExactly(3, 2, 1);
        assertThat(todos(ana, "", "", 4)).isEmpty();
        assertThat(paginas(ana, "", "")).isEqualTo(3);
        assertThat(put("/reclamo/todos/0", new App.AutenticacionFiltro(ana, new App.Filtro("", ""))).estado())
                .isEqualTo(400);
    }

    @Test
    void elVecinoVeTodosYFiltraPorPropiosOPorSector() {
        App.Autenticacion ana = vecino(tokenDe(ANA));
        App.Autenticacion beto = vecino(tokenDe(BETO));
        crear(ana, ANA, FAROLA);
        crear(beto, BETO, BACHE);

        List<App.Reclamo> todos = todos(ana, "", "", 1);
        assertThat(todos).hasSize(2);
        // El documento solo vuelve en los propios
        assertThat(todos).extracting(r -> r.documento).containsExactly(null, ANA);

        assertThat(todos(ana, "documento", ANA, 1)).extracting(r -> r.idReclamo).containsExactly(1);
        assertThat(todos(ana, "sector", "CALLES Y VEREDAS", 1)).extracting(r -> r.idReclamo).containsExactly(2);
        assertThat(todos(ana, "sector", "No existe", 1)).isEmpty();
        assertThat(paginas(ana, "sector", "alumbrado público")).isEqualTo(1);
        assertThat(paginas(ana, "sector", "No existe")).isZero();

        assertThat(put("/reclamo/todos/1", new App.AutenticacionFiltro(ana, new App.Filtro("documento", BETO)))
                .estado()).isEqualTo(403);
        assertThat(put("/reclamo/todos/1", new App.AutenticacionFiltro(ana, new App.Filtro("raro", "")))
                .estado()).isEqualTo(400);
    }

    @Test
    void elEmpleadoVeSoloSuSectorMandeLoQueMande() {
        App.Autenticacion ana = vecino(tokenDe(ANA));
        App.Reclamo farola = crear(ana, ANA, FAROLA);
        App.Reclamo bache = crear(ana, ANA, BACHE);
        App.Autenticacion electricista = empleado(tokenDe(ELECTRICISTA));

        for (App.Filtro filtro : new App.Filtro[] {new App.Filtro("sector", "Calles y veredas"),
                new App.Filtro("sector", null), new App.Filtro("", ""), null}) {
            List<App.Reclamo> vistos = lista(
                    put("/reclamo/todos/1", new App.AutenticacionFiltro(electricista, filtro)), App.Reclamo.class);
            assertThat(vistos).extracting(r -> r.idReclamo).containsExactly(farola.idReclamo);
        }
        assertThat(paginas(electricista, "sector", "Calles y veredas")).isEqualTo(1);

        assertThat(put("/reclamo/particular/" + farola.idReclamo, electricista).estado()).isEqualTo(200);
        assertThat(put("/reclamo/particular/" + bache.idReclamo, electricista).estado()).isEqualTo(403);
        assertThat(get("/reclamo/fotos/" + bache.idReclamo, electricista.token).estado()).isEqualTo(403);
        assertThat(get("/reclamo/movimientos/" + bache.idReclamo, electricista.token).estado()).isEqualTo(403);
    }

    @Test
    void subeImagenesYLasSirveSinToken() {
        String ana = tokenDe(ANA);
        crear(vecino(ana), ANA, FAROLA);

        assertThat(subir("/reclamo/subirImagenes/1", ana, JPG, PNG).estado()).isEqualTo(200);

        List<String> urls = lista(get("/reclamo/fotos/1", ana), String.class);
        assertThat(urls).hasSize(2);
        assertThat(urls.get(0)).startsWith(url("/archivos/")).endsWith(".jpg");
        assertThat(urls.get(1)).endsWith(".png");

        Respuesta imagen = enviar(java.net.http.HttpRequest.newBuilder(java.net.URI.create(urls.get(0))));
        assertThat(imagen.estado()).isEqualTo(200);
        assertThat(imagen.bytes()).isEqualTo(JPG);
        assertThat(imagen.cabeceras().firstValue("Content-Type")).contains("image/jpeg");
        assertThat(imagen.cabeceras().firstValue("X-Content-Type-Options")).contains("nosniff");
    }

    @Test
    void admiteHastaSieteImagenesPorReclamoDeVecino() {
        String ana = tokenDe(ANA);
        crear(vecino(ana), ANA, FAROLA);
        byte[][] siete = new byte[7][];
        Arrays.fill(siete, JPG);

        assertThat(subir("/reclamo/subirImagenes/1", ana, siete).estado()).isEqualTo(200);
        assertThat(subir("/reclamo/subirImagenes/1", ana, JPG).estado()).isEqualTo(400);
        assertThat(lista(get("/reclamo/fotos/1", ana), String.class)).hasSize(7);

        String vial = tokenDe(VIAL);
        crear(empleado(vial), null, BACHE);
        assertThat(subir("/reclamo/subirImagenes/2", vial, siete).estado()).isEqualTo(200);
        assertThat(subir("/reclamo/subirImagenes/2", vial, JPG).estado()).isEqualTo(200);
    }

    @Test
    void rechazaLoQueNoCorrespondeSinGuardarNada() {
        String ana = tokenDe(ANA);
        crear(vecino(ana), ANA, FAROLA);

        assertThat(subir("/reclamo/subirImagenes/1", tokenDe(BETO), JPG).estado()).isEqualTo(403);
        assertThat(subir("/reclamo/subirImagenes/1", tokenDe(ELECTRICISTA), JPG).estado()).isEqualTo(403);
        assertThat(subir("/reclamo/subirImagenes/99", ana, JPG).estado()).isEqualTo(404);
        // Un archivo con nombre de foto pero contenido de otra cosa
        assertThat(subir("/reclamo/subirImagenes/1", ana, JPG, TEXTO).estado()).isEqualTo(400);
        assertThat(subir("/reclamo/subirImagenes/1", ana, Arrays.copyOf(JPG, 10 * 1024 * 1024 + 1)).estado())
                .isEqualTo(413);
        assertThat(subir("/reclamo/subirImagenes/1", ana).estado()).isEqualTo(400);

        assertThat(lista(get("/reclamo/fotos/1", ana), String.class)).isEmpty();
    }

    @Test
    void soloSirveNombresGenerados() {
        for (String nombre : new String[] {"foto.jpg", "..%2Fpom.xml",
                "00000000-0000-0000-0000-000000000000.jpg", "00000000-0000-0000-0000-000000000000.exe"}) {
            assertThat(get("/archivos/" + nombre, null).estado()).as(nombre).isIn(400, 404);
        }
    }

    @Test
    void unSitioNuevoNoMuestraElDocumentoDeQuienLoMarco() {
        App.Autenticacion ana = vecino(tokenDe(ANA));
        var delMapa = new App.Sitio(BigDecimal.valueOf(39.56968069719455), BigDecimal.valueOf(2.6505419523701215),
                "Sitio creado por el usuario" + ANA);

        Respuesta respuesta = post("/sitio/nuevo", new App.AutenticacionSitio(ana, delMapa));

        assertThat(respuesta.estado()).isEqualTo(201);
        assertThat(respuesta.texto()).isEqualTo("3");
        App.Sitio sitio = leer(get("/sitio/particular/3", ana.token), App.Sitio.class);
        assertThat(sitio.descripcion).isEqualTo("Sitio creado por el usuario #3");
        assertThat(sitio.latitud).isEqualByComparingTo(delMapa.latitud);
        assertThat(sitio.longitud).isEqualByComparingTo(delMapa.longitud);
    }
}
