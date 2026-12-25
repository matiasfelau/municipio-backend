package ar.edu.uade.municipio.service;

import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.CatalogoDto;
import ar.edu.uade.municipio.entity.Sitio;
import ar.edu.uade.municipio.repository.DesperfectoRepository;
import ar.edu.uade.municipio.repository.RubroRepository;
import ar.edu.uade.municipio.repository.SitioRepository;
import ar.edu.uade.municipio.security.Sesion;

/** Rubros, desperfectos y sitios. */
@Service
public class CatalogoService {

    private static final Logger log = LoggerFactory.getLogger(CatalogoService.class);

    /** Lo que la app escribe, seguido del documento, al marcar un sitio en el mapa. */
    private static final String SITIO_DEL_MAPA = "Sitio creado por el usuario";
    private static final Sort POR_ID = Sort.by("id");

    private final RubroRepository rubros;
    private final DesperfectoRepository desperfectos;
    private final SitioRepository sitios;

    public CatalogoService(RubroRepository rubros, DesperfectoRepository desperfectos, SitioRepository sitios) {
        this.rubros = rubros;
        this.desperfectos = desperfectos;
        this.sitios = sitios;
    }

    public List<CatalogoDto.Rubro> rubros() {
        return rubros.findAll(POR_ID).stream()
                .map(rubro -> new CatalogoDto.Rubro(rubro.getId(), rubro.getDescripcion()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogoDto.Desperfecto> desperfectos() {
        return desperfectos.findAll(POR_ID).stream()
                .map(desperfecto -> new CatalogoDto.Desperfecto(desperfecto.getId(), desperfecto.getDescripcion(),
                        desperfecto.getRubro().getId()))
                .toList();
    }

    public List<CatalogoDto.Sitio> sitios() {
        return sitios.findAll(POR_ID).stream().map(CatalogoService::respuesta).toList();
    }

    public CatalogoDto.Sitio sitio(Integer id) {
        return sitios.findById(id).map(CatalogoService::respuesta).orElseThrow(Errores::noExiste);
    }

    /**
     * La descripción de un sitio la ven todos, y la app pone en ella el documento de quien lo marcó: se cambia por el
     * número del sitio, que además mantiene distintas las opciones de la lista.
     */
    @Transactional
    public Integer crearSitio(Sesion sesion, CatalogoDto.SitioNuevo nuevo) {
        String descripcion = nuevo.descripcion().strip();
        Sitio sitio = sitios.save(new Sitio(nuevo.latitud(), nuevo.longitud(), descripcion));
        if (descripcion.startsWith(SITIO_DEL_MAPA)) {
            sitio.describir(SITIO_DEL_MAPA + " #" + sitio.getId());
        } else {
            sitio.describir(Pattern.compile(Pattern.quote(sesion.documento()), Pattern.CASE_INSENSITIVE)
                    .matcher(descripcion)
                    .replaceAll("#" + sitio.getId()));
        }
        log.atInfo().addKeyValue("sitio", sitio.getId()).log("sitio.creado");
        return sitio.getId();
    }

    private static CatalogoDto.Sitio respuesta(Sitio sitio) {
        return new CatalogoDto.Sitio(sitio.getId(), sitio.getLatitud(), sitio.getLongitud(), sitio.getDescripcion());
    }
}
