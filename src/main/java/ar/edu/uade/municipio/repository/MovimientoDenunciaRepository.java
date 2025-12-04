package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.MovimientoDenuncia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoDenunciaRepository extends JpaRepository<MovimientoDenuncia, Integer> {
    List<MovimientoDenuncia> findByIdDenuncia(Integer idDenuncia);
}
