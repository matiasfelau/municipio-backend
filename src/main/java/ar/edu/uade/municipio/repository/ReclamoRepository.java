package ar.edu.uade.municipio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import ar.edu.uade.municipio.entity.Reclamo;
import jakarta.persistence.LockModeType;

public interface ReclamoRepository extends JpaRepository<Reclamo, Integer>, JpaSpecificationExecutor<Reclamo> {

    /** Bloquea el reclamo para que dos subidas simultáneas no superen el límite de imágenes. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reclamo r where r.id = :id")
    Optional<Reclamo> buscarParaAdjuntar(Integer id);
}
