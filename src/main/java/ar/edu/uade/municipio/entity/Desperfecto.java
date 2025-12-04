package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "desperfectos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Desperfecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_desperfecto")
    private Integer idDesperfecto;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "id_rubro")
    private Integer idRubro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rubro", insertable = false, updatable = false)
    private Sector sector;
}
