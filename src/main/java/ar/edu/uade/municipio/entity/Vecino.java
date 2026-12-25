package ar.edu.uade.municipio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Persona del padrón. Tiene cuenta recién cuando tiene contraseña. */
@Entity
public class Vecino {

    @Id
    private String documento;

    private String nombre;
    private String apellido;
    private String email;
    private String passwordHash;
    private boolean primerIngresoPendiente;

    protected Vecino() {
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isPrimerIngresoPendiente() {
        return primerIngresoPendiente;
    }

    public void asignarPasswordGenerada(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.primerIngresoPendiente = true;
    }

    public void confirmarPrimerIngreso(String passwordHashNuevo) {
        if (passwordHashNuevo != null) {
            this.passwordHash = passwordHashNuevo;
        }
        this.primerIngresoPendiente = false;
    }
}
