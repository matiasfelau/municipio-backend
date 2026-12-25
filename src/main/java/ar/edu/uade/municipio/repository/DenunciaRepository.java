package ar.edu.uade.municipio.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.uade.municipio.entity.Denuncia;

public interface DenunciaRepository extends JpaRepository<Denuncia, Integer> {

    Page<Denuncia> findByDocumento(String documento, Pageable pagina);

    long countByDocumento(String documento);
}
