package ar.edu.uade.municipio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;

@Entity
public class MovimientoReclamo extends Movimiento {

    private Integer reclamoId;

    protected MovimientoReclamo() {
    }

    public MovimientoReclamo(Integer reclamoId, String responsable, String causa, LocalDateTime fecha) {
        super(responsable, causa, fecha);
        this.reclamoId = reclamoId;
    }

    public Integer getReclamoId() {
        return reclamoId;
    }
}
