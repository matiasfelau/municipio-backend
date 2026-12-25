package ar.edu.uade.municipio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Rubro;

public interface RubroRepository extends JpaRepository<Rubro, Integer> {

    Optional<Rubro> findByDescripcionIgnoreCase(String descripcion);
}
