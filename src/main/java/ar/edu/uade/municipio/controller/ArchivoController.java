package ar.edu.uade.municipio.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.security.Publico;
import ar.edu.uade.municipio.service.ArchivoService;
import ar.edu.uade.municipio.service.TipoArchivo;

@RestController
public class ArchivoController {

    private final ArchivoService archivos;

    public ArchivoController(ArchivoService archivos) {
        this.archivos = archivos;
    }

    /** Público porque la app pide las imágenes sin token; el nombre no se puede adivinar. */
    @Publico
    @GetMapping("/archivos/{nombre}")
    public ResponseEntity<Resource> archivo(@PathVariable String nombre) {
        Resource archivo = archivos.cargar(nombre);
        TipoArchivo tipo = TipoArchivo.deNombre(nombre);
        ResponseEntity.BodyBuilder respuesta = ResponseEntity.ok()
                .contentType(tipo.contenido())
                .header("X-Content-Type-Options", "nosniff");
        if (tipo == TipoArchivo.OTRO) {
            respuesta.header(HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment().filename(nombre).build().toString());
        }
        return respuesta.body(archivo);
    }
}
