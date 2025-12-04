package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.entity.Desperfecto;
import ar.edu.uade.municipio.entity.Sector;
import ar.edu.uade.municipio.entity.Sitio;
import ar.edu.uade.municipio.repository.DesperfectoRepository;
import ar.edu.uade.municipio.repository.SectorRepository;
import ar.edu.uade.municipio.repository.SitioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    @Autowired
    private SectorRepository sectorRepository;

    @Autowired
    private DesperfectoRepository desperfectoRepository;

    @Autowired
    private SitioRepository sitioRepository;

    public List<Sector> obtenerSectores() {
        return sectorRepository.findAll();
    }

    public List<Desperfecto> obtenerDesperfectos() {
        return desperfectoRepository.findAll();
    }

    public List<Sitio> obtenerSitios() {
        return sitioRepository.findAll();
    }

    public Sitio obtenerSitio(Integer idSitio) {
        return sitioRepository.findById(idSitio)
            .orElseThrow(() -> new RuntimeException("Sitio no encontrado"));
    }

    @Transactional
    public Integer crearSitio(Sitio sitio) {
        Sitio sitioSaved = sitioRepository.save(sitio);
        return sitioSaved.getIdSitio();
    }
}
