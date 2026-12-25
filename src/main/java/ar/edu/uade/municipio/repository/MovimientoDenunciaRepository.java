package ar.edu.uade.municipio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.MovimientoDenuncia;

public interface MovimientoDenunciaRepository extends JpaRepository<MovimientoDenuncia, Integer> {

    List<MovimientoDenuncia> findByDenunciaIdOrderByFechaAscIdAsc(Integer denunciaId);
}
