package ar.edu.uade.municipio.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Sitio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private BigDecimal latitud;
    private BigDecimal longitud;
    private String descripcion;

    protected Sitio() {
    }

    public Sitio(BigDecimal latitud, BigDecimal longitud, String descripcion) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.descripcion = descripcion;
    }

    public Integer getId() {
        return id;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void describir(String descripcion) {
        this.descripcion = descripcion;
    }
}
