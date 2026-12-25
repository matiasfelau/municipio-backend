package ar.edu.uade.municipio.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Publicacion;

public interface PublicacionRepository extends JpaRepository<Publicacion, Integer> {

    @Override
    @EntityGraph(attributePaths = "comercio")
    Page<Publicacion> findAll(Pageable pagina);
}
