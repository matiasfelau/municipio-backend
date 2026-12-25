package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/** Pruebas por HTTP contra PostgreSQL, con un padrón mínimo que se vuelve a cargar antes de cada una. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
        "JWT_SECRET=" + ApiTest.SECRETO,
        "municipio.archivos=target/archivos-de-prueba"
})
@Import(BaseDeDatos.class)
abstract class ApiTest {

    static final String SECRETO = "una-clave-solo-para-las-pruebas-de-32-bytes-o-mas";

    static final String ANA = "DNI11111111";
    static final String BETO = "DNI22222222";
    /** En el padrón, sin cuenta. */
    static final String CARO = "DNI33333333";
    static final String CLAVE = "clave-de-prueba";
    static final int ELECTRICISTA = 100;
    static final int VIAL = 200;

    static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2, 3};
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};
    static final byte[] PDF = "%PDF-1.4 prueba".getBytes(StandardCharsets.US_ASCII);
    static final byte[] TEXTO = "esto no es una imagen".getBytes(StandardCharsets.US_ASCII);

    final Gson gson = new Gson();

    private final HttpClient cliente = HttpClient.newHttpClient();

    @LocalServerPort
    int puerto;

    @Autowired
    JdbcTemplate base;

    @Autowired
    PasswordEncoder codificador;

    @MockitoBean
    JavaMailSender correo;

    record Respuesta(int estado, byte[] bytes, java.net.http.HttpHeaders cabeceras) {

        String texto() {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    @BeforeEach
    void cargarPadron() {
        base.execute("""
                truncate rubro, desperfecto, sitio, vecino, empleado, reclamo, movimiento_reclamo, denuncia,
                    movimiento_denuncia, comercio, profesional, publicacion, reclamo_archivo, denuncia_archivo,
                    comercio_archivo, profesional_archivo, publicacion_archivo restart identity cascade""");
        String hash = codificador.encode(CLAVE);
        base.update("insert into rubro (descripcion) values ('Alumbrado público'), ('Calles y veredas')");
        base.update("""
                insert into desperfecto (descripcion, rubro_id)
                values ('Farola apagada', 1), ('Bache en la calzada', 2)""");
        base.update("""
                insert into sitio (latitud, longitud, descripcion)
                values (39.5714, 2.6505, 'Plaza Mayor'), (39.5757, 2.6544, 'Plaza de España')""");
        base.update("""
                insert into vecino (documento, nombre, apellido, email, password_hash)
                values (?, 'Ana', 'Pérez', 'ana@example.com', ?), (?, 'Beto', 'Gómez', 'beto@example.com', ?)""",
                ANA, hash, BETO, hash);
        base.update("""
                insert into vecino (documento, nombre, apellido)
                values (?, 'Caro', 'López'), ('PASAAA123456', 'Dani', 'Rossi')""", CARO);
        base.update("""
                insert into empleado (legajo, nombre, apellido, documento, password_hash, rubro_id)
                values (?, 'Elena', 'Luz', 'DNI44444444', ?, 1), (?, 'Víctor', 'Calle', 'DNI55555555', ?, 2)""",
                ELECTRICISTA, hash, VIAL, hash);
    }

    String url(String ruta) {
        return "http://localhost:" + puerto + ruta;
    }

    Respuesta enviar(HttpRequest.Builder pedido) {
        try {
            HttpResponse<byte[]> respuesta = cliente.send(pedido.build(), BodyHandlers.ofByteArray());
            return new Respuesta(respuesta.statusCode(), respuesta.body(), respuesta.headers());
        } catch (IOException e) {
            throw new AssertionError(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }

    /** Un pedido como los de Retrofit: el cuerpo en JSON con Gson y, si hace falta, el token en la cabecera. */
    Respuesta pedir(String metodo, String ruta, Object cuerpo, String token) {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create(url(ruta)));
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        if (cuerpo == null) {
            pedido.method(metodo, BodyPublishers.noBody());
        } else {
            pedido.header("Content-Type", "application/json; charset=UTF-8")
                    .method(metodo, BodyPublishers.ofString(gson.toJson(cuerpo)));
        }
        return enviar(pedido);
    }

    Respuesta get(String ruta, String token) {
        return pedir("GET", ruta, null, token);
    }

    Respuesta put(String ruta, Object cuerpo) {
        return pedir("PUT", ruta, cuerpo, null);
    }

    Respuesta post(String ruta, Object cuerpo) {
        return pedir("POST", ruta, cuerpo, null);
    }

    <T> T leer(Respuesta respuesta, Class<T> tipo) {
        assertThat(respuesta.estado()).as(respuesta.texto()).isBetween(200, 299);
        return gson.fromJson(respuesta.texto(), tipo);
    }

    <T> List<T> lista(Respuesta respuesta, Class<T> tipo) {
        assertThat(respuesta.estado()).as(respuesta.texto()).isEqualTo(200);
        Type lista = TypeToken.getParameterized(List.class, tipo).getType();
        return gson.fromJson(respuesta.texto(), lista);
    }

    /** Sube archivos como {@code ApiService.uploadImages}: multipart con una parte {@code images} por archivo. */
    Respuesta subir(String ruta, String token, byte[]... archivos) {
        String limite = "limite-de-prueba";
        ByteArrayOutputStream cuerpo = new ByteArrayOutputStream();
        for (byte[] archivo : archivos) {
            cuerpo.writeBytes(("--" + limite + "\r\n"
                    + "Content-Disposition: form-data; name=\"images\"; filename=\"foto.jpg\"\r\n"
                    + "Content-Type: multipart/form-data\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            cuerpo.writeBytes(archivo);
            cuerpo.writeBytes("\r\n".getBytes(StandardCharsets.US_ASCII));
        }
        cuerpo.writeBytes(("--" + limite + "--\r\n").getBytes(StandardCharsets.US_ASCII));
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create(url(ruta)))
                .header("Content-Type", "multipart/form-data; boundary=" + limite)
                .POST(BodyPublishers.ofByteArray(cuerpo.toByteArray()));
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        return enviar(pedido);
    }

    String tokenDe(String documento) {
        return leer(post("/vecino/ingreso", new App.CredencialVecino(documento, CLAVE, "")), App.Token.class).token;
    }

    String tokenDe(int legajo) {
        return leer(post("/empleado/ingreso", new App.Empleado(legajo, CLAVE)), App.Token.class).token;
    }

    static App.Autenticacion vecino(String token) {
        return new App.Autenticacion(token, "Vecino");
    }

    static App.Autenticacion empleado(String token) {
        return new App.Autenticacion(token, "Empleado");
    }

    static String base64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}
