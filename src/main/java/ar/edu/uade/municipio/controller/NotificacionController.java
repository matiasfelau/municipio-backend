package ar.edu.uade.municipio.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.security.Publico;

@RestController
@RequestMapping("/notificacion")
public class NotificacionController {

    /** La app registra su token de push; no se guarda porque este backend no envía notificaciones. */
    @Publico
    @PostMapping("/token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void token() {
        // Nada que hacer: sin la cuenta de servicio de Firebase no hay a quién avisar
    }
}
