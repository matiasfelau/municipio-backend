package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;

class CuentasTest extends ApiTest {

    private String passwordEnviadaA(String destinatario) {
        ArgumentCaptor<SimpleMailMessage> mensaje = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(correo, timeout(5000)).send(mensaje.capture());
        assertThat(mensaje.getValue().getTo()).containsExactly(destinatario);
        Matcher password = Pattern.compile("Contraseña: (\\S+)").matcher(mensaje.getValue().getText());
        assertThat(password.find()).isTrue();
        return password.group(1);
    }

    private Respuesta ingresar(String documento, String password) {
        return post("/vecino/ingreso", new App.CredencialVecino(documento, password, ""));
    }

    @Test
    void registroPrimerIngresoYCambioDePassword() {
        Respuesta registro = post("/vecino/registro", new App.CredencialVecino(CARO, "", "Caro@Example.com"));
        assertThat(registro.estado()).isEqualTo(201);
        assertThat(registro.texto()).isEqualTo("true");
        String generada = passwordEnviadaA("caro@example.com");

        String token = leer(ingresar(CARO, generada), App.Token.class).token;
        Respuesta pendiente = get("/vecino/confirmar-primer-ingreso/" + CARO, token);
        assertThat(pendiente.estado()).isEqualTo(200);
        assertThat(pendiente.texto()).isEqualTo("true");

        Respuesta cambio = pedir("PUT", "/vecino/primer-ingreso",
                new App.CredencialVecino(CARO, "mi-clave-nueva", ""), token);
        assertThat(cambio.estado()).isEqualTo(200);
        assertThat(cambio.texto()).isEqualTo("true");

        assertThat(get("/vecino/confirmar-primer-ingreso/" + CARO, token).estado()).isEqualTo(400);
        assertThat(ingresar(CARO, generada).estado()).isEqualTo(400);
        assertThat(ingresar(CARO, "mi-clave-nueva").estado()).isEqualTo(200);
    }

    @Test
    void confirmarSinCambiarMantieneLaPasswordGenerada() {
        post("/vecino/registro", new App.CredencialVecino("PASaaa123456", "", "dani@example.com"));
        String generada = passwordEnviadaA("dani@example.com");
        String token = leer(ingresar("PASAAA123456", generada), App.Token.class).token;

        assertThat(pedir("PUT", "/vecino/primer-ingreso", new App.CredencialVecino("PASaaa123456", "", ""), token)
                .estado()).isEqualTo(200);

        assertThat(get("/vecino/confirmar-primer-ingreso/PASaaa123456", token).estado()).isEqualTo(400);
        assertThat(ingresar("PASAAA123456", generada).estado()).isEqualTo(200);
    }

    @Test
    void noRegistraFueraDelPadronConCuentaNiConCorreoUsado() {
        var fueraDelPadron = new App.CredencialVecino("DNI99999999", "", "x@example.com");
        var conCuenta = new App.CredencialVecino(ANA, "", "otro@example.com");
        var correoUsado = new App.CredencialVecino(CARO, "", "ANA@example.com");
        var sinCorreo = new App.CredencialVecino(CARO, "", "");
        var correoInvalido = new App.CredencialVecino(CARO, "", "no-es-un-correo");

        for (var credencial : new App.CredencialVecino[] {fueraDelPadron, conCuenta, correoUsado, sinCorreo,
                correoInvalido}) {
            assertThat(post("/vecino/registro", credencial).estado()).isEqualTo(400);
        }
        verify(correo, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void siElCorreoNoSaleLaCuentaNoQuedaCreada() {
        doThrow(new MailSendException("sin servidor")).when(correo).send(any(SimpleMailMessage.class));

        Respuesta respuesta = post("/vecino/registro", new App.CredencialVecino(CARO, "", "caro@example.com"));

        assertThat(respuesta.estado()).isEqualTo(500);
        assertThat(respuesta.texto()).contains("\"id\"").doesNotContain("sin servidor");
        assertThat(base.queryForObject("select password_hash from vecino where documento = ?", String.class, CARO))
                .isNull();
    }

    @Test
    void usuarioInexistenteYPasswordIncorrectaDanElMismoError() {
        Respuesta incorrecta = ingresar(ANA, "otra");
        Respuesta inexistente = ingresar("DNI99999999", "otra");
        Respuesta sinCuenta = ingresar(CARO, "");

        assertThat(incorrecta.estado()).isEqualTo(400);
        assertThat(inexistente.texto()).isEqualTo(incorrecta.texto());
        assertThat(sinCuenta.texto()).isEqualTo(incorrecta.texto());
        assertThat(ingresar(ANA, "x".repeat(100)).estado()).isEqualTo(400);
    }

    @Test
    void recuperarCambiaLaPasswordSoloSiCoincidenDocumentoYCorreo() {
        Respuesta recuperacion = put("/vecino/recuperacion", new App.CredencialVecino(ANA, "", "ana@example.com"));
        assertThat(recuperacion.estado()).isEqualTo(200);
        assertThat(recuperacion.texto()).isEqualTo("true");

        String generada = passwordEnviadaA("ana@example.com");
        // La recuperación corre aparte: el correo sale antes de que la contraseña quede guardada
        await().untilAsserted(() -> assertThat(ingresar(ANA, generada).estado()).isEqualTo(200));
        assertThat(ingresar(ANA, CLAVE).estado()).isEqualTo(400);
    }

    @Test
    void recuperarRespondeIgualAunqueNoCorresponda() {
        for (var credencial : new App.CredencialVecino[] {
                new App.CredencialVecino(ANA, "", "beto@example.com"),
                new App.CredencialVecino(CARO, "", "caro@example.com"),
                new App.CredencialVecino("DNI99999999", "", "x@example.com")}) {
            Respuesta respuesta = put("/vecino/recuperacion", credencial);
            assertThat(respuesta.estado()).isEqualTo(200);
            assertThat(respuesta.texto()).isEqualTo("true");
        }
        verify(correo, after(1000).never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void elPerfilNoDevuelveLaPasswordYEsSoloElPropio() {
        String ana = tokenDe(ANA);

        Respuesta respuesta = get("/vecino/perfil/" + ANA, ana);
        App.Vecino perfil = leer(respuesta, App.Vecino.class);
        assertThat(perfil.nombre).isEqualTo("Ana");
        assertThat(perfil.apellido).isEqualTo("Pérez");
        assertThat(perfil.documento).isEqualTo(ANA);
        assertThat(perfil.email).isEqualTo("ana@example.com");
        assertThat(respuesta.texto()).doesNotContain("password");

        assertThat(get("/vecino/perfil/" + BETO, ana).estado()).isEqualTo(403);
        assertThat(get("/vecino/confirmar-primer-ingreso/" + BETO, ana).estado()).isEqualTo(403);
        assertThat(pedir("PUT", "/vecino/primer-ingreso", new App.CredencialVecino(BETO, "robada", ""), ana)
                .estado()).isEqualTo(403);
        assertThat(ingresar(BETO, CLAVE).estado()).isEqualTo(200);
        assertThat(get("/vecino/perfil/" + ANA, tokenDe(ELECTRICISTA)).estado()).isEqualTo(403);
    }

    @Test
    void elEmpleadoIngresaConSuLegajoYVeSoloSuPerfil() {
        String token = tokenDe(ELECTRICISTA);

        Respuesta respuesta = get("/empleado/perfil/" + ELECTRICISTA, token);
        App.Empleado perfil = leer(respuesta, App.Empleado.class);
        assertThat(perfil.legajo).isEqualTo(ELECTRICISTA);
        assertThat(perfil.nombre).isEqualTo("Elena");
        assertThat(perfil.apellido).isEqualTo("Luz");
        assertThat(perfil.documento).isEqualTo("DNI44444444");
        assertThat(perfil.sector).isEqualTo("Alumbrado público");
        assertThat(respuesta.texto()).doesNotContain("password");

        assertThat(get("/empleado/perfil/" + VIAL, token).estado()).isEqualTo(403);
        assertThat(get("/empleado/perfil/" + ELECTRICISTA, tokenDe(ANA)).estado()).isEqualTo(403);
        assertThat(post("/empleado/ingreso", new App.Empleado(ELECTRICISTA, "otra")).estado()).isEqualTo(400);
        assertThat(post("/empleado/ingreso", new App.Empleado(999, CLAVE)).estado()).isEqualTo(400);
    }
}
