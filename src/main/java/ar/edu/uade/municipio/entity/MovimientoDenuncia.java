package ar.edu.uade.municipio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;

@Entity
public class MovimientoDenuncia extends Movimiento {

    private Integer denunciaId;

    protected MovimientoDenuncia() {
    }

    public MovimientoDenuncia(Integer denunciaId, String responsable, String causa, LocalDateTime fecha) {
        super(responsable, causa, fecha);
        this.denunciaId = denunciaId;
    }

    public Integer getDenunciaId() {
        return denunciaId;
    }
}
