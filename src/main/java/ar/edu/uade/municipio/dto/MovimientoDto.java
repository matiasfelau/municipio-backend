package ar.edu.uade.municipio.dto;

import java.time.LocalDateTime;

/** Lleva {@code idReclamo} o {@code idDenuncia}, según de qué sea. */
public record MovimientoDto(
        Integer idMovimiento,
        String responsable,
        String causa,
        LocalDateTime fecha,
        Integer idReclamo,
        Integer idDenuncia) {
}
