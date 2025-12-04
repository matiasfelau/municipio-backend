package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vecinos_denunciados")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VecinoDenunciado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_denuncia", nullable = false)
    private Integer idDenuncia;

    @Column(name = "documento", nullable = false, length = 20)
    private String documento;

    @Column(name = "direccion", length = 300)
    private String direccion;

    @Column(name = "nombre", length = 100)
    private String nombre;

    @Column(name = "apellido", length = 100)
    private String apellido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_denuncia", insertable = false, updatable = false)
    private Denuncia denuncia;
}
