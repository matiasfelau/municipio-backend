package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "comercios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comercio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comercio")
    private Integer idComercio;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "documento", nullable = false, length = 20)
    private String documento;

    @Column(name = "direccion", length = 300)
    private String direccion;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "telefono")
    private Integer telefono;

    @Column(name = "apertura", length = 10)
    private String apertura;

    @Column(name = "cierre", length = 10)
    private String cierre;

    @Column(name = "latitud", precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 10, scale = 7)
    private BigDecimal longitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "documento_vecino", referencedColumnName = "documento", insertable = false, updatable = false)
    private Vecino vecino;
}
