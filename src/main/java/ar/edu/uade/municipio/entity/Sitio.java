package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "sitios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sitio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sitio")
    private Integer idSitio;

    @Column(name = "latitud", precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 10, scale = 7)
    private BigDecimal longitud;

    @Column(name = "calle", length = 200)
    private String calle;

    @Column(name = "numero")
    private Integer numero;

    @Column(name = "entre_calle_a", length = 200)
    private String entreCalleA;

    @Column(name = "entre_calle_b", length = 200)
    private String entreCalleB;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "a_cargo_de", length = 200)
    private String aCargoDe;

    @Column(name = "apertura")
    private LocalTime apertura;

    @Column(name = "cierre")
    private LocalTime cierre;

    @Column(name = "comentarios", columnDefinition = "TEXT")
    private String comentarios;
}
