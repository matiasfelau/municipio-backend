package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.entity.Reclamo;
import ar.edu.uade.municipio.entity.MovimientoReclamo;
import ar.edu.uade.municipio.repository.ReclamoRepository;
import ar.edu.uade.municipio.repository.MovimientoReclamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReclamoService {

    @Autowired
    private ReclamoRepository reclamoRepository;

    @Autowired
    private MovimientoReclamoRepository movimientoReclamoRepository;

    public List<Reclamo> obtenerReclamos(int pagina, String tipoFiltro, String datoFiltro) {
        Pageable pageable = PageRequest.of(pagina, 10);
        Page<Reclamo> page;

        if (tipoFiltro != null && tipoFiltro.equals("estado")) {
            page = reclamoRepository.findByEstado(datoFiltro, pageable);
        } else if (tipoFiltro != null && tipoFiltro.equals("documento")) {
            page = reclamoRepository.findByDocumento(datoFiltro, pageable);
        } else {
            page = reclamoRepository.findAll(pageable);
        }

        return page.getContent();
    }

    public Reclamo obtenerReclamo(Integer id) {
        return reclamoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reclamo no encontrado"));
    }

    public Integer obtenerCantidadPaginas(String tipoFiltro, String datoFiltro) {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reclamo> page;

        if (tipoFiltro != null && tipoFiltro.equals("estado")) {
            page = reclamoRepository.findByEstado(datoFiltro, pageable);
        } else if (tipoFiltro != null && tipoFiltro.equals("documento")) {
            page = reclamoRepository.findByDocumento(datoFiltro, pageable);
        } else {
            page = reclamoRepository.findAll(pageable);
        }

        return page.getTotalPages();
    }

    @Transactional
    public Reclamo crearReclamo(Reclamo reclamo) {
        reclamo.setEstado("PENDIENTE");
        return reclamoRepository.save(reclamo);
    }

    public List<MovimientoReclamo> obtenerMovimientos(Integer idReclamo) {
        return movimientoReclamoRepository.findByIdReclamo(idReclamo);
    }
}
