package ar.edu.uade.municipio.entity;

import java.time.LocalDateTime;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/** Un paso en la historia de un reclamo o de una denuncia. */
@MappedSuperclass
public abstract class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String responsable;
    private String causa;
    private LocalDateTime fecha;

    protected Movimiento() {
    }

    protected Movimiento(String responsable, String causa, LocalDateTime fecha) {
        this.responsable = responsable;
        this.causa = causa;
        this.fecha = fecha;
    }

    public Integer getId() {
        return id;
    }

    public String getResponsable() {
        return responsable;
    }

    public String getCausa() {
        return causa;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
