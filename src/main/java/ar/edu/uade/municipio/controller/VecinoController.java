package ar.edu.uade.municipio.controller;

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

import ar.edu.uade.municipio.dto.TokenDto;
import ar.edu.uade.municipio.dto.VecinoDto;
import ar.edu.uade.municipio.security.Publico;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.VecinoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/vecino")
public class VecinoController {

    private final VecinoService vecinos;

    public VecinoController(VecinoService vecinos) {
        this.vecinos = vecinos;
    }

    @Publico
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public boolean registro(@Valid @RequestBody VecinoDto.Credencial credencial) {
        vecinos.registrar(credencial);
        return true;
    }

    @Publico
    @PostMapping("/ingreso")
    public TokenDto ingreso(@Valid @RequestBody VecinoDto.Credencial credencial) {
        return vecinos.ingresar(credencial);
    }

    @Publico
    @PutMapping("/recuperacion")
    public boolean recuperacion(@Valid @RequestBody VecinoDto.Credencial credencial) {
        vecinos.recuperar(credencial);
        return true;
    }

    @PreAuthorize("hasRole('VECINO')")
    @GetMapping("/confirmar-primer-ingreso/{documento}")
    public boolean confirmarPrimerIngreso(@AuthenticationPrincipal Sesion sesion, @PathVariable String documento) {
        return vecinos.usaPasswordGenerada(sesion, documento);
    }

    @PreAuthorize("hasRole('VECINO')")
    @PutMapping("/primer-ingreso")
    public boolean primerIngreso(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody VecinoDto.Credencial credencial) {
        vecinos.confirmarPrimerIngreso(sesion, credencial);
        return true;
    }

    @PreAuthorize("hasRole('VECINO')")
    @GetMapping("/perfil/{documento}")
    public VecinoDto.Perfil perfil(@AuthenticationPrincipal Sesion sesion, @PathVariable String documento) {
        return vecinos.perfil(sesion, documento);
    }
}
