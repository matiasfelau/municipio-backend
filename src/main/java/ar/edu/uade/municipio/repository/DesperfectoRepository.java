package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Desperfecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DesperfectoRepository extends JpaRepository<Desperfecto, Integer> {
}
