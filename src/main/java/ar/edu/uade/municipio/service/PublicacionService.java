package ar.edu.uade.municipio.service;

import java.time.Clock;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.PublicacionDto;
import ar.edu.uade.municipio.entity.Comercio;
import ar.edu.uade.municipio.entity.Publicacion;
import ar.edu.uade.municipio.repository.ComercioRepository;
import ar.edu.uade.municipio.repository.PublicacionRepository;
import ar.edu.uade.municipio.security.Sesion;

@Service
public class PublicacionService {

    private static final Logger log = LoggerFactory.getLogger(PublicacionService.class);

    private final PublicacionRepository publicaciones;
    private final ComercioRepository comercios;
    private final ArchivoService archivos;
    private final Clock reloj;

    public PublicacionService(PublicacionRepository publicaciones, ComercioRepository comercios,
            ArchivoService archivos, Clock reloj) {
        this.publicaciones = publicaciones;
        this.comercios = comercios;
        this.archivos = archivos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<PublicacionDto.Respuesta> listar(int pagina) {
        return publicaciones.findAll(Paginas.pedir(pagina)).stream().map(this::respuesta).toList();
    }

    public int paginas() {
        return Paginas.cantidad(publicaciones.count());
    }

    @Transactional
    public PublicacionDto.Respuesta crear(Sesion sesion, PublicacionDto.Nueva nueva) {
        Comercio autor = comercios
                .findFirstByDocumentoAndNombreOrderByIdDesc(sesion.documento(), nueva.autor())
                .orElseThrow(() -> Errores.invalido("El autor tiene que ser un comercio tuyo"));
        List<String> imagenes = archivos.guardarBase64(nueva.imageUris(), false);
        Publicacion publicacion = publicaciones.save(new Publicacion(autor, nueva.titulo(), nueva.descripcion(),
                Movimientos.ahora(reloj), imagenes));
        log.atInfo().addKeyValue("publicacion", publicacion.getId()).log("publicacion.creada");
        return respuesta(publicacion);
    }

    private PublicacionDto.Respuesta respuesta(Publicacion publicacion) {
        return new PublicacionDto.Respuesta(publicacion.getId(), publicacion.getTitulo(), publicacion.getDescripcion(),
                publicacion.getComercio().getNombre(), publicacion.getFecha(), archivos.urls(publicacion.getArchivos()));
    }
}
