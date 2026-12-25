package ar.edu.uade.municipio.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.dto.CatalogoDto;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.CatalogoService;
import jakarta.validation.Valid;

@RestController
public class CatalogoController {

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @PutMapping("/rubro/todos")
    public List<CatalogoDto.Rubro> rubros() {
        return catalogo.rubros();
    }

    @PutMapping("/desperfecto/todos")
    public List<CatalogoDto.Desperfecto> desperfectos() {
        return catalogo.desperfectos();
    }

    @PutMapping("/sitio/todos")
    public List<CatalogoDto.Sitio> sitios() {
        return catalogo.sitios();
    }

    @GetMapping("/sitio/particular/{id}")
    public CatalogoDto.Sitio sitio(@PathVariable Integer id) {
        return catalogo.sitio(id);
    }

    @PostMapping("/sitio/nuevo")
    @ResponseStatus(HttpStatus.CREATED)
    public Integer nuevoSitio(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody CatalogoDto.AltaSitio alta) {
        return catalogo.crearSitio(sesion, alta.sitio());
    }
}
