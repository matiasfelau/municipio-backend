package ar.edu.uade.municipio.entity;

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
public class Reclamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String descripcion;
    private String estado;

    /** Documento de quien lo creó, sea vecino o empleado. */
    private String documento;

    private boolean creadoPorVecino;
    private Integer sitioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Desperfecto desperfecto;

    @ElementCollection
    @CollectionTable(name = "reclamo_archivo", joinColumns = @JoinColumn(name = "reclamo_id"))
    @OrderColumn(name = "orden")
    @Column(name = "nombre")
    private List<String> archivos = new ArrayList<>();

    protected Reclamo() {
    }

    public Reclamo(String descripcion, String estado, String documento, boolean creadoPorVecino, Integer sitioId,
            Desperfecto desperfecto) {
        this.descripcion = descripcion;
        this.estado = estado;
        this.documento = documento;
        this.creadoPorVecino = creadoPorVecino;
        this.sitioId = sitioId;
        this.desperfecto = desperfecto;
    }

    public Integer getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public String getDocumento() {
        return documento;
    }

    public boolean isCreadoPorVecino() {
        return creadoPorVecino;
    }

    public Integer getSitioId() {
        return sitioId;
    }

    public Desperfecto getDesperfecto() {
        return desperfecto;
    }

    public List<String> getArchivos() {
        return archivos;
    }
}
