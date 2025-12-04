package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.VecinoDenunciado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VecinoDenunciadoRepository extends JpaRepository<VecinoDenunciado, Integer> {
    Optional<VecinoDenunciado> findByIdDenuncia(Integer idDenuncia);
}
