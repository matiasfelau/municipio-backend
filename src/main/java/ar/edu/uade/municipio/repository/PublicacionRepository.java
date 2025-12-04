package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Publicacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PublicacionRepository extends JpaRepository<Publicacion, Integer> {
    Page<Publicacion> findAll(Pageable pageable);
}
