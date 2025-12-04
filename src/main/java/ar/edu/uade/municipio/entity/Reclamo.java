package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reclamos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reclamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reclamo")
    private Integer idReclamo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado;

    @Column(name = "documento", nullable = false, length = 20)
    private String documento;

    @Column(name = "id_sitio")
    private Integer idSitio;

    @Column(name = "id_desperfecto", nullable = false)
    private Integer idDesperfecto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento", referencedColumnName = "documento", insertable = false, updatable = false)
    private Vecino vecino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sitio", insertable = false, updatable = false)
    private Sitio sitio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_desperfecto", insertable = false, updatable = false)
    private Desperfecto desperfecto;
}
