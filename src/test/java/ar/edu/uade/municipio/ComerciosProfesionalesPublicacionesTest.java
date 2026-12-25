package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

class ComerciosProfesionalesPublicacionesTest extends ApiTest {

    private static App.Comercio comercio(String nombre, String documento, List<String> imagenes) {
        App.Comercio comercio = new App.Comercio();
        comercio.nombre = nombre;
        comercio.documento = documento;
        comercio.direccion = "Calle 1";
        comercio.descripcion = "";
        comercio.telefono = 971000000;
        comercio.apertura = "09:00";
        comercio.cierre = "18:30";
        comercio.latitud = new BigDecimal("39.5714");
        comercio.longitud = new BigDecimal("2.6505");
        comercio.images = imagenes;
        return comercio;
    }

    private Respuesta crear(String token, App.Comercio comercio) {
        return post("/comercio/nuevo", new App.AutenticacionComercio(vecino(token), comercio));
    }

    private Respuesta crear(String token, App.Profesional profesional) {
        return post("/profesionales/nuevo", new App.AutenticacionProfesional(vecino(token), profesional));
    }

    private Respuesta publicar(String token, App.Publicacion publicacion) {
        return post("/publicaciones/nuevaPublicacion",
                new App.AutenticacionPublicacion(publicacion, vecino(token)));
    }

    @Test
    void creaUnComercioConImagenes() {
        String ana = tokenDe(ANA);

        Respuesta respuesta = crear(ana, comercio("Kiosco", ANA, Arrays.asList(base64(JPG), null)));

        assertThat(respuesta.estado()).isEqualTo(201);
        App.Comercio creado = leer(respuesta, App.Comercio.class);
        assertThat(creado.idComercio).isEqualTo(1);
        assertThat(creado.apertura).isEqualTo("09:00");
        assertThat(creado.cierre).isEqualTo("18:30");
        assertThat(creado.documento).isEqualTo(ANA);
        assertThat(lista(get("/comercio/fotos/1", ana), String.class)).singleElement().asString().endsWith(".jpg");
    }

    @Test
    void admiteImagenesDeHastaDiezMegasEnBase64() {
        String ana = tokenDe(ANA);
        byte[] limite = Arrays.copyOf(JPG, 10 * 1024 * 1024);
        byte[] excedida = Arrays.copyOf(JPG, 10 * 1024 * 1024 + 1);

        assertThat(crear(ana, comercio("Grande", ANA, List.of(base64(limite), base64(limite)))).estado())
                .isEqualTo(201);
        assertThat(crear(ana, comercio("Excedida", ANA, List.of(base64(excedida)))).estado()).isEqualTo(413);
        assertThat(leer(put("/comercio/cantidadPaginas", vecino(ana)), Integer.class)).isEqualTo(1);
        assertThat(lista(put("/comercio/propios/" + ANA, vecino(ana)), App.Comercio.class))
                .extracting(c -> c.nombre).containsExactly("Grande");
    }

    @Test
    void listaComerciosYMuestraElDocumentoSoloASuDueno() {
        String ana = tokenDe(ANA);
        String beto = tokenDe(BETO);
        IntStream.range(0, 11).forEach(i -> crear(ana, comercio("Local " + i, ANA, List.of())));

        List<App.Comercio> primera = lista(put("/comercio/todos/1", vecino(beto)), App.Comercio.class);
        assertThat(primera).hasSize(10).allSatisfy(c -> {
            assertThat(c.documento).isNull();
            assertThat(c.apertura).matches("\\d{2}:\\d{2}");
            assertThat(c.cierre).matches("\\d{2}:\\d{2}");
        });
        assertThat(primera.get(0).idComercio).isEqualTo(11);
        assertThat(lista(put("/comercio/todos/2", vecino(ana)), App.Comercio.class))
                .extracting(c -> c.documento).containsExactly(ANA);
        assertThat(leer(put("/comercio/cantidadPaginas", vecino(beto)), Integer.class)).isEqualTo(2);
        assertThat(leer(put("/comercio/particular/1", vecino(beto)), App.Comercio.class).nombre)
                .isEqualTo("Local 0");
        assertThat(put("/comercio/particular/99", vecino(beto)).estado()).isEqualTo(404);
        assertThat(get("/comercio/fotos/99", beto).estado()).isEqualTo(404);
        // El empleado también puede mirar
        assertThat(put("/comercio/todos/1", empleado(tokenDe(VIAL))).estado()).isEqualTo(200);

        assertThat(lista(put("/comercio/propios/" + ANA, vecino(ana)), App.Comercio.class)).hasSize(11);
        assertThat(lista(put("/comercio/propios/" + BETO, vecino(beto)), App.Comercio.class)).isEmpty();
        assertThat(put("/comercio/propios/" + ANA, vecino(beto)).estado()).isEqualTo(403);
    }

    @Test
    void rechazaComerciosInvalidos() {
        String ana = tokenDe(ANA);
        App.Comercio sinHorario = comercio("x", ANA, List.of());
        sinHorario.apertura = null;

        assertThat(crear(ana, sinHorario).estado()).isEqualTo(400);
        assertThat(crear(ana, comercio("", ANA, List.of())).estado()).isEqualTo(400);
        assertThat(crear(ana, comercio("x", ANA, List.of(base64(TEXTO)))).estado()).isEqualTo(400);
        assertThat(crear(ana, comercio("x", ANA, List.of("%%%"))).estado()).isEqualTo(400);
        assertThat(crear(ana, comercio("x", BETO, List.of())).estado()).isEqualTo(403);
        assertThat(crear(tokenDe(VIAL), comercio("x", null, List.of())).estado()).isEqualTo(403);
        assertThat(leer(put("/comercio/cantidadPaginas", vecino(ana)), Integer.class)).isZero();
    }

    @Test
    void creaYListaProfesionales() {
        String ana = tokenDe(ANA);

        Respuesta respuesta = crear(ana,
                new App.Profesional("Juan", "alumbrado público", ANA, Arrays.asList(null, base64(PNG))));
        assertThat(respuesta.estado()).isEqualTo(201);
        assertThat(leer(respuesta, App.Profesional.class).rubro).isEqualTo("Alumbrado público");
        crear(ana, new App.Profesional("Sin fotos", "Calles y veredas", ANA, List.of()));

        // El invitado no tiene token
        List<App.Profesional> invitado = lista(put("/profesionales/todos/1",
                new App.Autenticacion(null, "Invitado")), App.Profesional.class);
        assertThat(invitado).hasSize(2).allSatisfy(p -> {
            assertThat(p.images).isNotNull();
            assertThat(p.inicioJornada).isEqualTo("08:00");
            assertThat(p.finJornada).isEqualTo("17:30");
            assertThat(p.latitud).isNotNull();
            assertThat(p.longitud).isNotNull();
            assertThat(p.documento).isNull();
        });
        assertThat(invitado.get(0).images).isEmpty();
        assertThat(invitado.get(1).images).singleElement().asString().startsWith(url("/archivos/")).endsWith(".png");
        assertThat(lista(put("/profesionales/todos/1", vecino(ana)), App.Profesional.class))
                .extracting(p -> p.documento).containsOnly(ANA);
        assertThat(leer(put("/profesionales/cantidad-paginas", vecino(ana)), Integer.class)).isEqualTo(1);
        assertThat(lista(put("/profesionales/todos/2", vecino(ana)), App.Profesional.class)).isEmpty();
    }

    @Test
    void rechazaProfesionalesInvalidos() {
        String ana = tokenDe(ANA);
        var sinCorreo = new App.Profesional("Juan", "Alumbrado público", ANA, List.of());
        sinCorreo.email = "no-es-un-correo";

        assertThat(crear(ana, sinCorreo).estado()).isEqualTo(400);
        assertThat(crear(ana, new App.Profesional("Juan", "Inexistente", ANA, List.of())).estado()).isEqualTo(400);
        assertThat(crear(ana, new App.Profesional("Juan", "Alumbrado público", BETO, List.of())).estado())
                .isEqualTo(403);
        assertThat(crear(tokenDe(VIAL), new App.Profesional("Juan", "Alumbrado público", null, List.of()))
                .estado()).isEqualTo(403);
    }

    @Test
    void publicaEnNombreDeUnComercioPropio() {
        String ana = tokenDe(ANA);
        crear(ana, comercio("Kiosco", ANA, List.of()));

        Respuesta respuesta = publicar(ana, new App.Publicacion("Oferta", "Kiosco", Arrays.asList(base64(JPG), null)));

        assertThat(respuesta.estado()).isEqualTo(201);
        App.Publicacion creada = leer(respuesta, App.Publicacion.class);
        assertThat(creada.autor).isEqualTo("Kiosco");
        assertThat(creada.fecha).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
        assertThat(creada.imageUris).singleElement().asString().endsWith(".jpg");

        publicar(ana, new App.Publicacion("Sin fotos", "Kiosco", List.of()));
        List<App.Publicacion> invitado = lista(put("/publicaciones/1",
                new App.Autenticacion(null, "Invitado")), App.Publicacion.class);
        assertThat(invitado).extracting(p -> p.titulo).containsExactly("Sin fotos", "Oferta");
        assertThat(invitado.get(0).imageUris).isEmpty();
        assertThat(leer(put("/publicaciones/cantidadPaginas", new App.Autenticacion(null, "Invitado")),
                Integer.class)).isEqualTo(1);
        assertThat(lista(put("/publicaciones/2", vecino(ana)), App.Publicacion.class)).isEmpty();
    }

    @Test
    void elAutorTieneQueSerUnComercioDelVecino() {
        String ana = tokenDe(ANA);
        String beto = tokenDe(BETO);
        crear(ana, comercio("Kiosco", ANA, List.of()));

        assertThat(publicar(beto, new App.Publicacion("x", "Kiosco", List.of())).estado()).isEqualTo(400);
        assertThat(publicar(ana, new App.Publicacion("x", "No existe", List.of())).estado()).isEqualTo(400);
        assertThat(publicar(tokenDe(VIAL), new App.Publicacion("x", "Kiosco", List.of())).estado()).isEqualTo(403);
    }
}
