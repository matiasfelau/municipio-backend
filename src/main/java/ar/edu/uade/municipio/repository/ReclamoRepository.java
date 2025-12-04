package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Reclamo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReclamoRepository extends JpaRepository<Reclamo, Integer> {
    Page<Reclamo> findAll(Pageable pageable);
    Page<Reclamo> findByEstado(String estado, Pageable pageable);
    Page<Reclamo> findByDocumento(String documento, Pageable pageable);
}
