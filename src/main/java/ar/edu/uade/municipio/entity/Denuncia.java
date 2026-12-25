package ar.edu.uade.municipio.entity;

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
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String documento;
    private String descripcion;
    private String estado;
    private String denunciadoNombre;
    private String denunciadoApellido;
    private String denunciadoDireccion;

    @ElementCollection
    @CollectionTable(name = "denuncia_archivo", joinColumns = @JoinColumn(name = "denuncia_id"))
    @OrderColumn(name = "orden")
    @Column(name = "nombre")
    private List<String> archivos = new ArrayList<>();

    protected Denuncia() {
    }

    public Denuncia(String documento, String descripcion, String estado, String denunciadoNombre,
            String denunciadoApellido, String denunciadoDireccion, List<String> archivos) {
        this.documento = documento;
        this.descripcion = descripcion;
        this.estado = estado;
        this.denunciadoNombre = denunciadoNombre;
        this.denunciadoApellido = denunciadoApellido;
        this.denunciadoDireccion = denunciadoDireccion;
        this.archivos.addAll(archivos);
    }

    public Integer getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    /** Nombre y apellido del vecino, o nombre del comercio. */
    public String getDenunciado() {
        return denunciadoApellido == null ? denunciadoNombre : denunciadoNombre + " " + denunciadoApellido;
    }

    public List<String> getArchivos() {
        return archivos;
    }
}
