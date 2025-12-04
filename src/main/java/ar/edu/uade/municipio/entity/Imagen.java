package ar.edu.uade.municipio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "imagenes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Imagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType; // RECLAMO, DENUNCIA, COMERCIO, PROFESIONAL, PUBLICACION

    @Column(name = "entity_id", nullable = false)
    private Integer entityId;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_name", nullable = false, length = 300)
    private String fileName;
}
