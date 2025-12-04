package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.ComercioDenunciado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComercioDenunciadoRepository extends JpaRepository<ComercioDenunciado, Integer> {
    Optional<ComercioDenunciado> findByIdDenuncia(Integer idDenuncia);
}
