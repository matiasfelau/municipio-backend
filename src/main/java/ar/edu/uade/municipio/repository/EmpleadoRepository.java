package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    Optional<Empleado> findByLegajo(Integer legajo);
    Optional<Empleado> findByDocumento(String documento);
}
