package ar.edu.uade.municipio.repository;

import ar.edu.uade.municipio.entity.Denuncia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DenunciaRepository extends JpaRepository<Denuncia, Integer> {
    Page<Denuncia> findAll(Pageable pageable);
    Page<Denuncia> findByDocumento(String documento, Pageable pageable);
}
