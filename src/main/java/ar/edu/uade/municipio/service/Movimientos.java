package ar.edu.uade.municipio.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Lo común al primer movimiento de un reclamo o de una denuncia. */
final class Movimientos {

    static final String ESTADO_INICIAL = "Nuevo";

    private Movimientos() {
    }

    static LocalDateTime ahora(Clock reloj) {
        return LocalDateTime.now(reloj).truncatedTo(ChronoUnit.SECONDS);
    }
}
