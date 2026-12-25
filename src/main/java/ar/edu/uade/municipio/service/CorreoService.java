package ar.edu.uade.municipio.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
class CorreoService {

    private final JavaMailSender correo;
    private final String remitente;

    CorreoService(JavaMailSender correo, @Value("${municipio.correo-remitente}") String remitente) {
        this.correo = correo;
        this.remitente = remitente;
    }

    void enviarPassword(String destinatario, String nombre, String password) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Tu contraseña de Mi Municipio");
        mensaje.setText("""
                Hola, %s:

                Contraseña: %s

                Ingresá con ella en la app. Al entrar vas a poder cambiarla.
                """.formatted(nombre, password));
        correo.send(mensaje);
    }
}
