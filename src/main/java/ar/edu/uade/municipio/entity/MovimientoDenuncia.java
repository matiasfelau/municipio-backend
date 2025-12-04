package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movimientos_denuncia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoDenuncia {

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

    @Column(name = "id_denuncia", nullable = false)
    private Integer idDenuncia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_denuncia", insertable = false, updatable = false)
    private Denuncia denuncia;
}
