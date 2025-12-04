package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.entity.Publicacion;
import ar.edu.uade.municipio.repository.PublicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PublicacionService {

    @Autowired
    private PublicacionRepository publicacionRepository;

    public List<Publicacion> obtenerPublicaciones(int pagina) {
        Pageable pageable = PageRequest.of(pagina, 10);
        Page<Publicacion> page = publicacionRepository.findAll(pageable);
        return page.getContent();
    }

    public Integer obtenerCantidadPaginas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Publicacion> page = publicacionRepository.findAll(pageable);
        return page.getTotalPages();
    }

    @Transactional
    public Publicacion crearPublicacion(Publicacion publicacion) {
        return publicacionRepository.save(publicacion);
    }
}
