package ar.edu.uade.municipio.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.ComercioDto;
import ar.edu.uade.municipio.entity.Comercio;
import ar.edu.uade.municipio.repository.ComercioRepository;
import ar.edu.uade.municipio.security.Sesion;

@Service
public class ComercioService {

    private static final Logger log = LoggerFactory.getLogger(ComercioService.class);

    private final ComercioRepository comercios;
    private final ArchivoService archivos;

    public ComercioService(ComercioRepository comercios, ArchivoService archivos) {
        this.comercios = comercios;
        this.archivos = archivos;
    }

    public List<ComercioDto.Respuesta> listar(Sesion sesion, int pagina) {
        return comercios.findAll(Paginas.pedir(pagina)).stream()
                .map(comercio -> respuesta(sesion, comercio))
                .toList();
    }

    public int paginas() {
        return Paginas.cantidad(comercios.count());
    }

    public ComercioDto.Respuesta buscar(Sesion sesion, Integer id) {
        return respuesta(sesion, comercio(id));
    }

    public List<ComercioDto.Respuesta> propios(Sesion sesion, String documento) {
        return comercios.findByDocumentoOrderByIdDesc(sesion.documentoPropio(documento)).stream()
                .map(comercio -> respuesta(sesion, comercio))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> fotos(Integer id) {
        return archivos.urls(comercio(id).getArchivos());
    }

    @Transactional
    public ComercioDto.Respuesta crear(Sesion sesion, ComercioDto.Nuevo nuevo) {
        String documento = sesion.documentoPropio(nuevo.documento());
        List<String> imagenes = archivos.guardarBase64(nuevo.images(), false);
        Comercio comercio = comercios.save(new Comercio(documento, nuevo.nombre(), nuevo.direccion(),
                nuevo.descripcion(), nuevo.telefono(), nuevo.apertura(), nuevo.cierre(), nuevo.latitud(),
                nuevo.longitud(), imagenes));
        log.atInfo().addKeyValue("comercio", comercio.getId()).log("comercio.creado");
        return respuesta(sesion, comercio);
    }

    private Comercio comercio(Integer id) {
        return comercios.findById(id).orElseThrow(Errores::noExiste);
    }

    private static ComercioDto.Respuesta respuesta(Sesion sesion, Comercio comercio) {
        return new ComercioDto.Respuesta(comercio.getId(), comercio.getNombre(),
                comercio.getDocumento().equals(sesion.documento()) ? comercio.getDocumento() : null,
                comercio.getDireccion(), comercio.getDescripcion(), comercio.getTelefono(), comercio.getApertura(),
                comercio.getCierre(), comercio.getLatitud(), comercio.getLongitud());
    }
}
