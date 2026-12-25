package ar.edu.uade.municipio.entity;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;

@Entity
public class Profesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String documento;
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Rubro rubro;

    private String descripcion;
    private String direccion;
    private Integer telefono;
    private String email;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private LocalTime inicioJornada;
    private LocalTime finJornada;

    @ElementCollection
    @CollectionTable(name = "profesional_archivo", joinColumns = @JoinColumn(name = "profesional_id"))
    @OrderColumn(name = "orden")
    @Column(name = "nombre")
    private List<String> archivos = new ArrayList<>();

    protected Profesional() {
    }

    public Profesional(String documento, String nombre, Rubro rubro, String descripcion, String direccion,
            Integer telefono, String email, BigDecimal latitud, BigDecimal longitud, LocalTime inicioJornada,
            LocalTime finJornada, List<String> archivos) {
        this.documento = documento;
        this.nombre = nombre;
        this.rubro = rubro;
        this.descripcion = descripcion;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.latitud = latitud;
        this.longitud = longitud;
        this.inicioJornada = inicioJornada;
        this.finJornada = finJornada;
        this.archivos.addAll(archivos);
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public Rubro getRubro() {
        return rubro;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDireccion() {
        return direccion;
    }

    public Integer getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public LocalTime getInicioJornada() {
        return inicioJornada;
    }

    public LocalTime getFinJornada() {
        return finJornada;
    }

    public List<String> getArchivos() {
        return archivos;
    }
}
