package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImagenRepository extends JpaRepository<Imagen, Integer> {
    List<Imagen> findByEntityTypeAndEntityId(String entityType, Integer entityId);
}
