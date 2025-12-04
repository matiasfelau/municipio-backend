package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "profesionales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Profesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profesional")
    private Integer idProfesional;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "rubro", nullable = false, length = 100)
    private String rubro;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "direccion", length = 300)
    private String direccion;

    @Column(name = "telefono")
    private Integer telefono;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "latitud", precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 10, scale = 7)
    private BigDecimal longitud;

    @Column(name = "inicio_jornada", length = 10)
    private String inicioJornada;

    @Column(name = "fin_jornada", length = 10)
    private String finJornada;

    @Column(name = "documento", nullable = false, length = 20)
    private String documento;
}
