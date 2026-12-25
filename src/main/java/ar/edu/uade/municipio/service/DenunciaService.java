package ar.edu.uade.municipio.service;

import java.time.Clock;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.DenunciaDto;
import ar.edu.uade.municipio.dto.MovimientoDto;
import ar.edu.uade.municipio.entity.Denuncia;
import ar.edu.uade.municipio.entity.MovimientoDenuncia;
import ar.edu.uade.municipio.repository.DenunciaRepository;
import ar.edu.uade.municipio.repository.MovimientoDenunciaRepository;
import ar.edu.uade.municipio.security.Sesion;

/** Cada vecino ve y crea solo sus denuncias. */
@Service
public class DenunciaService {

    private static final Logger log = LoggerFactory.getLogger(DenunciaService.class);

    private final DenunciaRepository denuncias;
    private final MovimientoDenunciaRepository movimientos;
    private final ArchivoService archivos;
    private final Clock reloj;

    public DenunciaService(DenunciaRepository denuncias, MovimientoDenunciaRepository movimientos,
            ArchivoService archivos, Clock reloj) {
        this.denuncias = denuncias;
        this.movimientos = movimientos;
        this.archivos = archivos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<DenunciaDto.Respuesta> listar(Sesion sesion, String documento, int pagina) {
        return denuncias.findByDocumento(sesion.documentoPropio(documento), Paginas.pedir(pagina)).stream()
                .map(DenunciaService::respuesta)
                .toList();
    }

    public int paginas(Sesion sesion) {
        return Paginas.cantidad(denuncias.countByDocumento(sesion.documento()));
    }

    @Transactional(readOnly = true)
    public DenunciaDto.Respuesta buscar(Sesion sesion, Integer id) {
        return respuesta(propia(sesion, id));
    }

    @Transactional(readOnly = true)
    public DenunciaDto.Denunciado denunciado(Sesion sesion, Integer id) {
        return new DenunciaDto.Denunciado(propia(sesion, id).getDenunciado());
    }

    @Transactional(readOnly = true)
    public List<String> fotos(Sesion sesion, Integer id) {
        return archivos.urls(propia(sesion, id).getArchivos());
    }

    @Transactional(readOnly = true)
    public List<MovimientoDto> movimientos(Sesion sesion, Integer id) {
        propia(sesion, id);
        return movimientos.findByDenunciaIdOrderByFechaAscIdAsc(id).stream()
                .map(movimiento -> new MovimientoDto(movimiento.getId(), movimiento.getResponsable(),
                        movimiento.getCausa(), movimiento.getFecha(), null, movimiento.getDenunciaId()))
                .toList();
    }

    @Transactional
    public DenunciaDto.Respuesta denunciarVecino(Sesion sesion, DenunciaDto.ContraVecino denuncia) {
        DenunciaDto.VecinoDenunciado denunciado = denuncia.vecinoDenunciado();
        return crear(sesion, denuncia.denuncia(), denunciado.nombre(), denunciado.apellido(), denunciado.direccion());
    }

    @Transactional
    public DenunciaDto.Respuesta denunciarComercio(Sesion sesion, DenunciaDto.ContraComercio denuncia) {
        DenunciaDto.ComercioDenunciado denunciado = denuncia.comercioDenunciado();
        return crear(sesion, denuncia.denuncia(), denunciado.nombre(), null, denunciado.direccion());
    }

    private DenunciaDto.Respuesta crear(Sesion sesion, DenunciaDto.Datos datos, String nombre, String apellido,
            String direccion) {
        String documento = sesion.documentoPropio(datos.documento());
        List<String> adjuntos = archivos.guardarBase64(datos.fileStrings(), true);
        Denuncia denuncia = denuncias.save(new Denuncia(documento, datos.descripcion(), Movimientos.ESTADO_INICIAL,
                nombre, apellido, direccion, adjuntos));
        movimientos.save(new MovimientoDenuncia(denuncia.getId(), "Vecino", "Denuncia creada",
                Movimientos.ahora(reloj)));
        log.atInfo().addKeyValue("denuncia", denuncia.getId()).log("denuncia.creada");
        return respuesta(denuncia);
    }

    private Denuncia propia(Sesion sesion, Integer id) {
        Denuncia denuncia = denuncias.findById(id).orElseThrow(Errores::noExiste);
        if (!denuncia.getDocumento().equals(sesion.documento())) {
            throw new AccessDeniedException("La denuncia es de otra persona");
        }
        return denuncia;
    }

    /** Solo se guardan las denuncias que aceptan la responsabilidad, y solo las ve su autor. */
    private static DenunciaDto.Respuesta respuesta(Denuncia denuncia) {
        return new DenunciaDto.Respuesta(denuncia.getId(), denuncia.getDescripcion(), denuncia.getEstado(), true,
                denuncia.getDocumento());
    }
}
