package ar.edu.uade.municipio.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.dto.PublicacionDto;
import ar.edu.uade.municipio.security.Publico;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.PublicacionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/publicaciones")
public class PublicacionController {

    private final PublicacionService publicaciones;

    public PublicacionController(PublicacionService publicaciones) {
        this.publicaciones = publicaciones;
    }

    @Publico
    @PutMapping("/{pagina}")
    public List<PublicacionDto.Respuesta> todas(@PathVariable int pagina) {
        return publicaciones.listar(pagina);
    }

    @Publico
    @PutMapping("/cantidadPaginas")
    public int cantidadPaginas() {
        return publicaciones.paginas();
    }

    @PreAuthorize("hasRole('VECINO')")
    @PostMapping("/nuevaPublicacion")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicacionDto.Respuesta nueva(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody PublicacionDto.Alta alta) {
        return publicaciones.crear(sesion, alta.publicacion());
    }
}
