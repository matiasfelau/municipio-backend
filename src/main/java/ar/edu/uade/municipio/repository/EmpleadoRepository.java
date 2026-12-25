package ar.edu.uade.municipio.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
}
