package ar.edu.uade.municipio.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.ProfesionalDto;
import ar.edu.uade.municipio.entity.Profesional;
import ar.edu.uade.municipio.entity.Rubro;
import ar.edu.uade.municipio.repository.ProfesionalRepository;
import ar.edu.uade.municipio.repository.RubroRepository;
import ar.edu.uade.municipio.security.Sesion;

@Service
public class ProfesionalService {

    private static final Logger log = LoggerFactory.getLogger(ProfesionalService.class);

    private final ProfesionalRepository profesionales;
    private final RubroRepository rubros;
    private final ArchivoService archivos;

    public ProfesionalService(ProfesionalRepository profesionales, RubroRepository rubros, ArchivoService archivos) {
        this.profesionales = profesionales;
        this.rubros = rubros;
        this.archivos = archivos;
    }

    /** @param sesion nula si consulta alguien sin ingresar */
    @Transactional(readOnly = true)
    public List<ProfesionalDto.Respuesta> listar(Sesion sesion, int pagina) {
        return profesionales.findAll(Paginas.pedir(pagina)).stream()
                .map(profesional -> respuesta(sesion, profesional))
                .toList();
    }

    public int paginas() {
        return Paginas.cantidad(profesionales.count());
    }

    @Transactional
    public ProfesionalDto.Respuesta crear(Sesion sesion, ProfesionalDto.Nuevo nuevo) {
        String documento = sesion.documentoPropio(nuevo.documento());
        Rubro rubro = rubros.findByDescripcionIgnoreCase(nuevo.rubro())
                .orElseThrow(() -> Errores.invalido("El rubro no existe"));
        List<String> imagenes = archivos.guardarBase64(nuevo.images(), false);
        Profesional profesional = profesionales.save(new Profesional(documento, nuevo.nombre(), rubro,
                nuevo.descripcion(), nuevo.direccion(), nuevo.telefono(), nuevo.email(), nuevo.latitud(),
                nuevo.longitud(), nuevo.inicioJornada(), nuevo.finJornada(), imagenes));
        log.atInfo().addKeyValue("rubro", rubro.getId()).log("profesional.creado");
        return respuesta(sesion, profesional);
    }

    private ProfesionalDto.Respuesta respuesta(Sesion sesion, Profesional profesional) {
        boolean propio = sesion != null && profesional.getDocumento().equals(sesion.documento());
        return new ProfesionalDto.Respuesta(profesional.getNombre(), profesional.getRubro().getDescripcion(),
                profesional.getDescripcion(), profesional.getDireccion(), profesional.getTelefono(),
                profesional.getEmail(), profesional.getLatitud(), profesional.getLongitud(),
                profesional.getInicioJornada(), profesional.getFinJornada(),
                propio ? profesional.getDocumento() : null, archivos.urls(profesional.getArchivos()));
    }
}
