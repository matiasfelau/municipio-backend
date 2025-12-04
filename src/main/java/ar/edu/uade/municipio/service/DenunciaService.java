package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.dto.DenunciadoDTO;
import ar.edu.uade.municipio.entity.*;
import ar.edu.uade.municipio.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DenunciaService {

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Autowired
    private VecinoDenunciadoRepository vecinoDenunciadoRepository;

    @Autowired
    private ComercioDenunciadoRepository comercioDenunciadoRepository;

    @Autowired
    private MovimientoDenunciaRepository movimientoDenunciaRepository;

    public List<Denuncia> obtenerDenuncias(int pagina, String documento) {
        Pageable pageable = PageRequest.of(pagina, 10);
        Page<Denuncia> page;

        if (documento != null && !documento.isEmpty()) {
            page = denunciaRepository.findByDocumento(documento, pageable);
        } else {
            page = denunciaRepository.findAll(pageable);
        }

        return page.getContent();
    }

    public Denuncia obtenerDenuncia(Integer id) {
        return denunciaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Denuncia no encontrada"));
    }

    public Integer obtenerCantidadPaginas() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Denuncia> page = denunciaRepository.findAll(pageable);
        return page.getTotalPages();
    }

    @Transactional
    public Denuncia crearDenunciaVecino(Denuncia denuncia, VecinoDenunciado vecinoDenunciado) {
        denuncia.setEstado("PENDIENTE");
        Denuncia denunciaSaved = denunciaRepository.save(denuncia);
        
        vecinoDenunciado.setIdDenuncia(denunciaSaved.getIdDenuncia());
        vecinoDenunciadoRepository.save(vecinoDenunciado);
        
        return denunciaSaved;
    }

    @Transactional
    public Denuncia crearDenunciaComercio(Denuncia denuncia, ComercioDenunciado comercioDenunciado) {
        denuncia.setEstado("PENDIENTE");
        Denuncia denunciaSaved = denunciaRepository.save(denuncia);
        
        comercioDenunciado.setIdDenuncia(denunciaSaved.getIdDenuncia());
        comercioDenunciadoRepository.save(comercioDenunciado);
        
        return denunciaSaved;
    }

    public DenunciadoDTO obtenerDenunciado(Integer idDenuncia) {
        // Primero buscar en vecinos denunciados
        var vecinoOpt = vecinoDenunciadoRepository.findByIdDenuncia(idDenuncia);
        if (vecinoOpt.isPresent()) {
            VecinoDenunciado vecino = vecinoOpt.get();
            return new DenunciadoDTO(vecino.getNombre() + " " + vecino.getApellido());
        }
        
        // Si no, buscar en comercios denunciados
        var comercioOpt = comercioDenunciadoRepository.findByIdDenuncia(idDenuncia);
        if (comercioOpt.isPresent()) {
            return new DenunciadoDTO(comercioOpt.get().getNombre());
        }
        
        return new DenunciadoDTO("Desconocido");
    }

    public List<MovimientoDenuncia> obtenerMovimientos(Integer idDenuncia) {
        return movimientoDenunciaRepository.findByIdDenuncia(idDenuncia);
    }
}
