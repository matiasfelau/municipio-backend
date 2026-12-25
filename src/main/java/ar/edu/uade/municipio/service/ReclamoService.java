package ar.edu.uade.municipio.service;

import java.time.Clock;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.MovimientoDto;
import ar.edu.uade.municipio.dto.ReclamoDto;
import ar.edu.uade.municipio.entity.Desperfecto;
import ar.edu.uade.municipio.entity.MovimientoReclamo;
import ar.edu.uade.municipio.entity.Reclamo;
import ar.edu.uade.municipio.repository.DesperfectoRepository;
import ar.edu.uade.municipio.repository.MovimientoReclamoRepository;
import ar.edu.uade.municipio.repository.ReclamoRepository;
import ar.edu.uade.municipio.repository.SitioRepository;
import ar.edu.uade.municipio.security.Sesion;

/** El vecino ve todos los reclamos; el empleado, solo los de su sector. */
@Service
public class ReclamoService {

    private static final Logger log = LoggerFactory.getLogger(ReclamoService.class);

    private static final int IMAGENES_POR_RECLAMO_DE_VECINO = 7;

    private final ReclamoRepository reclamos;
    private final MovimientoReclamoRepository movimientos;
    private final DesperfectoRepository desperfectos;
    private final SitioRepository sitios;
    private final ArchivoService archivos;
    private final Clock reloj;

    public ReclamoService(ReclamoRepository reclamos, MovimientoReclamoRepository movimientos,
            DesperfectoRepository desperfectos, SitioRepository sitios, ArchivoService archivos, Clock reloj) {
        this.reclamos = reclamos;
        this.movimientos = movimientos;
        this.desperfectos = desperfectos;
        this.sitios = sitios;
        this.archivos = archivos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<ReclamoDto.Respuesta> listar(Sesion sesion, ReclamoDto.Filtro filtro, int pagina) {
        return reclamos.findAll(alcance(sesion, filtro), Paginas.pedir(pagina)).stream()
                .map(reclamo -> respuesta(sesion, reclamo))
                .toList();
    }

    @Transactional(readOnly = true)
    public int paginas(Sesion sesion, ReclamoDto.Filtro filtro) {
        return Paginas.cantidad(reclamos.count(alcance(sesion, filtro)));
    }

    @Transactional(readOnly = true)
    public ReclamoDto.Respuesta buscar(Sesion sesion, Integer id) {
        return respuesta(sesion, visible(sesion, id));
    }

    @Transactional(readOnly = true)
    public List<String> fotos(Sesion sesion, Integer id) {
        return archivos.urls(visible(sesion, id).getArchivos());
    }

    @Transactional(readOnly = true)
    public List<MovimientoDto> movimientos(Sesion sesion, Integer id) {
        visible(sesion, id);
        return movimientos.findByReclamoIdOrderByFechaAscIdAsc(id).stream()
                .map(movimiento -> new MovimientoDto(movimiento.getId(), movimiento.getResponsable(),
                        movimiento.getCausa(), movimiento.getFecha(), movimiento.getReclamoId(), null))
                .toList();
    }

    @Transactional
    public ReclamoDto.Respuesta crear(Sesion sesion, ReclamoDto.Nuevo nuevo) {
        String documento = sesion.documentoPropio(nuevo.documento());
        Desperfecto desperfecto = desperfectos.findById(nuevo.idDesperfecto())
                .orElseThrow(() -> Errores.invalido("El desperfecto no existe"));
        if (!sitios.existsById(nuevo.idSitio())) {
            throw Errores.invalido("El sitio no existe");
        }
        Reclamo reclamo = reclamos.save(new Reclamo(nuevo.descripcion(), Movimientos.ESTADO_INICIAL, documento,
                sesion.esVecino(), nuevo.idSitio(), desperfecto));
        movimientos.save(new MovimientoReclamo(reclamo.getId(), sesion.esVecino() ? "Vecino" : "Inspector",
                "Reclamo creado", Movimientos.ahora(reloj)));
        log.atInfo().addKeyValue("reclamo", reclamo.getId()).addKeyValue("rol", sesion.rol()).log("reclamo.creado");
        return respuesta(sesion, reclamo);
    }

    /** Solo quien creó el reclamo le agrega imágenes. */
    @Transactional
    public void adjuntar(Sesion sesion, Integer id, List<byte[]> imagenes) {
        Reclamo reclamo = reclamos.buscarParaAdjuntar(id).orElseThrow(Errores::noExiste);
        if (reclamo.isCreadoPorVecino() != sesion.esVecino() || !reclamo.getDocumento().equals(sesion.documento())) {
            throw new AccessDeniedException("El reclamo es de otra persona");
        }
        if (reclamo.isCreadoPorVecino()
                && reclamo.getArchivos().size() + imagenes.size() > IMAGENES_POR_RECLAMO_DE_VECINO) {
            throw Errores.invalido("Un reclamo admite hasta " + IMAGENES_POR_RECLAMO_DE_VECINO + " imágenes");
        }
        reclamo.getArchivos().addAll(archivos.guardar(imagenes, false));
        log.atInfo().addKeyValue("reclamo", id).addKeyValue("imagenes", imagenes.size()).log("reclamo.adjuntado");
    }

    /** Qué reclamos entran en la consulta. El sector del empleado sale del token: la app a veces no lo manda. */
    private static Specification<Reclamo> alcance(Sesion sesion, ReclamoDto.Filtro filtro) {
        if (!sesion.esVecino()) {
            return (reclamo, consulta, cb) ->
                    cb.equal(reclamo.get("desperfecto").get("rubro").get("id"), sesion.idRubro());
        }
        String tipo = filtro == null || filtro.tipo() == null ? "" : filtro.tipo();
        return switch (tipo) {
            case "" -> Specification.unrestricted();
            case "documento" -> {
                String documento = sesion.documentoPropio(filtro.dato());
                yield (reclamo, consulta, cb) -> cb.and(
                        cb.equal(reclamo.get("documento"), documento),
                        cb.isTrue(reclamo.get("creadoPorVecino")));
            }
            case "sector" -> {
                String sector = filtro.dato() == null ? "" : filtro.dato().toLowerCase(Locale.ROOT);
                yield (reclamo, consulta, cb) -> cb.equal(
                        cb.lower(reclamo.get("desperfecto").get("rubro").get("descripcion")), sector);
            }
            default -> throw Errores.invalido("Filtro desconocido");
        };
    }

    private Reclamo visible(Sesion sesion, Integer id) {
        Reclamo reclamo = reclamos.findById(id).orElseThrow(Errores::noExiste);
        if (!sesion.esVecino() && !reclamo.getDesperfecto().getRubro().getId().equals(sesion.idRubro())) {
            throw new AccessDeniedException("El reclamo es de otro sector");
        }
        return reclamo;
    }

    private static ReclamoDto.Respuesta respuesta(Sesion sesion, Reclamo reclamo) {
        return new ReclamoDto.Respuesta(reclamo.getId(), reclamo.getDescripcion(), reclamo.getEstado(),
                reclamo.getDocumento().equals(sesion.documento()) ? reclamo.getDocumento() : null,
                reclamo.getSitioId(), reclamo.getDesperfecto().getId());
    }
}
