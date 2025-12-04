package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "comercios_denunciados")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComercioDenunciado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_denuncia", nullable = false)
    private Integer idDenuncia;

    @Column(name = "id_comercio", nullable = false)
    private Integer idComercio;

    @Column(name = "nombre", length = 200)
    private String nombre;

    @Column(name = "direccion", length = 300)
    private String direccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_denuncia", insertable = false, updatable = false)
    private Denuncia denuncia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_comercio", insertable = false, updatable = false)
    private Comercio comercio;
}
