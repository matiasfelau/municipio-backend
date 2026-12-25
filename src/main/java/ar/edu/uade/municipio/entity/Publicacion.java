package ar.edu.uade.municipio.entity;

import java.time.LocalDateTime;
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
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** El autor de una publicación es un comercio. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Comercio comercio;

    private String titulo;
    private String descripcion;
    private LocalDateTime fecha;

    @ElementCollection
    @CollectionTable(name = "publicacion_archivo", joinColumns = @JoinColumn(name = "publicacion_id"))
    @OrderColumn(name = "orden")
    @Column(name = "nombre")
    private List<String> archivos = new ArrayList<>();

    protected Publicacion() {
    }

    public Publicacion(Comercio comercio, String titulo, String descripcion, LocalDateTime fecha,
            List<String> archivos) {
        this.comercio = comercio;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.archivos.addAll(archivos);
    }

    public Integer getId() {
        return id;
    }

    public Comercio getComercio() {
        return comercio;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<String> getArchivos() {
        return archivos;
    }
}
