package ar.edu.uade.municipio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.MovimientoReclamo;

public interface MovimientoReclamoRepository extends JpaRepository<MovimientoReclamo, Integer> {

    List<MovimientoReclamo> findByReclamoIdOrderByFechaAscIdAsc(Integer reclamoId);
}
