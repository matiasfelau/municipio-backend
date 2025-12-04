package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Comercio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComercioRepository extends JpaRepository<Comercio, Integer> {
    Page<Comercio> findAll(Pageable pageable);
    List<Comercio> findByDocumento(String documento);
}
