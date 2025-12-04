package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.MovimientoReclamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoReclamoRepository extends JpaRepository<MovimientoReclamo, Integer> {
    List<MovimientoReclamo> findByIdReclamo(Integer idReclamo);
}
