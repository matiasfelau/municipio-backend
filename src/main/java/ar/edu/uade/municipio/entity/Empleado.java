package ar.edu.uade.municipio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Empleado {

    @Id
    private Integer legajo;

    private String nombre;
    private String apellido;
    private String documento;
    private String passwordHash;

    /** El sector del empleado es el rubro de los reclamos que atiende. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Rubro rubro;

    protected Empleado() {
    }

    public Integer getLegajo() {
        return legajo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getDocumento() {
        return documento;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Rubro getRubro() {
        return rubro;
    }
}
