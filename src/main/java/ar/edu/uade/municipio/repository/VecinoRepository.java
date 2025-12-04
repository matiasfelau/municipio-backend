package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Vecino;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VecinoRepository extends JpaRepository<Vecino, String> {
    Optional<Vecino> findByDocumento(String documento);
    Optional<Vecino> findByEmail(String email);
    boolean existsByDocumento(String documento);
    boolean existsByEmail(String email);
}
