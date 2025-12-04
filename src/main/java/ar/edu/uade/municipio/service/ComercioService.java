package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.entity.Comercio;
import ar.edu.uade.municipio.repository.ComercioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ComercioService {

    @Autowired
    private ComercioRepository comercioRepository;

    public List<Comercio> obtenerComercios(int pagina) {
        Pageable pageable = PageRequest.of(pagina, 10);
        Page<Comercio> page = comercioRepository.findAll(pageable);
        return page.getContent();
    }

    public Integer obtenerCantidadPaginas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Comercio> page = comercioRepository.findAll(pageable);
        return page.getTotalPages();
    }

    public Comercio obtenerComercio(Integer id) {
        return comercioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));
    }

    @Transactional
    public Comercio crearComercio(Comercio comercio) {
        return comercioRepository.save(comercio);
    }

    public List<Comercio> obtenerComerciosPorVecino(String documento) {
        return comercioRepository.findByDocumento(documento);
    }
}
