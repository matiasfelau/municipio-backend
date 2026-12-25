package ar.edu.uade.municipio.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.dto.EmpleadoDto;
import ar.edu.uade.municipio.dto.TokenDto;
import ar.edu.uade.municipio.security.Publico;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.EmpleadoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/empleado")
public class EmpleadoController {

    private final EmpleadoService empleados;

    public EmpleadoController(EmpleadoService empleados) {
        this.empleados = empleados;
    }

    @Publico
    @PostMapping("/ingreso")
    public TokenDto ingreso(@Valid @RequestBody EmpleadoDto.Credencial credencial) {
        return empleados.ingresar(credencial);
    }

    @PreAuthorize("hasRole('EMPLEADO')")
    @GetMapping("/perfil/{legajo}")
    public EmpleadoDto.Perfil perfil(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer legajo) {
        return empleados.perfil(sesion, legajo);
    }
}
