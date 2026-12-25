package ar.edu.uade.municipio.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Vecino;

public interface VecinoRepository extends JpaRepository<Vecino, String> {

    boolean existsByEmail(String email);
}
