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

import ar.edu.uade.municipio.dto.ProfesionalDto;
import ar.edu.uade.municipio.security.Publico;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.ProfesionalService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/profesionales")
public class ProfesionalController {

    private final ProfesionalService profesionales;

    public ProfesionalController(ProfesionalService profesionales) {
        this.profesionales = profesionales;
    }

    @Publico
    @PutMapping("/todos/{pagina}")
    public List<ProfesionalDto.Respuesta> todos(@AuthenticationPrincipal Sesion sesion, @PathVariable int pagina) {
        return profesionales.listar(sesion, pagina);
    }

    @Publico
    @PutMapping("/cantidad-paginas")
    public int cantidadPaginas() {
        return profesionales.paginas();
    }

    @PreAuthorize("hasRole('VECINO')")
    @PostMapping("/nuevo")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfesionalDto.Respuesta nuevo(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody ProfesionalDto.Alta alta) {
        return profesionales.crear(sesion, alta.profesional());
    }
}
