package ar.edu.uade.municipio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Comercio;

public interface ComercioRepository extends JpaRepository<Comercio, Integer> {

    List<Comercio> findByDocumentoOrderByIdDesc(String documento);

    Optional<Comercio> findFirstByDocumentoAndNombreOrderByIdDesc(String documento, String nombre);
}
