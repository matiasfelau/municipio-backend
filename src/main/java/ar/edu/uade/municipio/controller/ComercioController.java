package ar.edu.uade.municipio.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.dto.ComercioDto;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.ComercioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/comercio")
public class ComercioController {

    private final ComercioService comercios;

    public ComercioController(ComercioService comercios) {
        this.comercios = comercios;
    }

    @PutMapping("/todos/{pagina}")
    public List<ComercioDto.Respuesta> todos(@AuthenticationPrincipal Sesion sesion, @PathVariable int pagina) {
        return comercios.listar(sesion, pagina);
    }

    @PutMapping("/cantidadPaginas")
    public int cantidadPaginas() {
        return comercios.paginas();
    }

    @PutMapping("/particular/{id}")
    public ComercioDto.Respuesta particular(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return comercios.buscar(sesion, id);
    }

    @PreAuthorize("hasRole('VECINO')")
    @PutMapping("/propios/{documento}")
    public List<ComercioDto.Respuesta> propios(@AuthenticationPrincipal Sesion sesion,
            @PathVariable String documento) {
        return comercios.propios(sesion, documento);
    }

    @PreAuthorize("hasRole('VECINO')")
    @PostMapping("/nuevo")
    @ResponseStatus(HttpStatus.CREATED)
    public ComercioDto.Respuesta nuevo(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody ComercioDto.Alta alta) {
        return comercios.crear(sesion, alta.comercio());
    }

    @GetMapping("/fotos/{id}")
    public List<String> fotos(@PathVariable Integer id) {
        return comercios.fotos(id);
    }
}
