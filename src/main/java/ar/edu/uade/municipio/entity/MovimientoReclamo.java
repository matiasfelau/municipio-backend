package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_reclamo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoReclamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Integer idMovimiento;

    @Column(name = "responsable", length = 200)
    private String responsable;

    @Column(name = "causa", columnDefinition = "TEXT")
    private String causa;

    @Column(name = "fecha")
    private String fecha;

    @Column(name = "id_reclamo", nullable = false)
    private Integer idReclamo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reclamo", insertable = false, updatable = false)
    private Reclamo reclamo;
}
