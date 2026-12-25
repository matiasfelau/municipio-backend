package ar.edu.uade.municipio.entity;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;

@Entity
public class Comercio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String documento;
    private String nombre;
    private String direccion;
    private String descripcion;
    private Integer telefono;
    private LocalTime apertura;
    private LocalTime cierre;
    private BigDecimal latitud;
    private BigDecimal longitud;

    @ElementCollection
    @CollectionTable(name = "comercio_archivo", joinColumns = @JoinColumn(name = "comercio_id"))
    @OrderColumn(name = "orden")
    @Column(name = "nombre")
    private List<String> archivos = new ArrayList<>();

    protected Comercio() {
    }

    public Comercio(String documento, String nombre, String direccion, String descripcion, Integer telefono,
            LocalTime apertura, LocalTime cierre, BigDecimal latitud, BigDecimal longitud, List<String> archivos) {
        this.documento = documento;
        this.nombre = nombre;
        this.direccion = direccion;
        this.descripcion = descripcion;
        this.telefono = telefono;
        this.apertura = apertura;
        this.cierre = cierre;
        this.latitud = latitud;
        this.longitud = longitud;
        this.archivos.addAll(archivos);
    }

    public Integer getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Integer getTelefono() {
        return telefono;
    }

    public LocalTime getApertura() {
        return apertura;
    }

    public LocalTime getCierre() {
        return cierre;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public List<String> getArchivos() {
        return archivos;
    }
}
