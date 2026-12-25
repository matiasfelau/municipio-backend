package ar.edu.uade.municipio.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Errores {

    private Errores() {
    }

    static ResponseStatusException invalido(String detalle) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, detalle);
    }

    static ResponseStatusException noExiste() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe");
    }

    static ResponseStatusException demasiadoGrande() {
        return new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "Los archivos son demasiado grandes");
    }
}
