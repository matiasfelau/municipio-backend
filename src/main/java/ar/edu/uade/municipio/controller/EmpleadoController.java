package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.TokenDTO;
import ar.edu.uade.municipio.entity.Empleado;
import ar.edu.uade.municipio.service.EmpleadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/empleado")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;

    @PostMapping("/ingreso")
    public ResponseEntity<TokenDTO> login(@RequestBody Empleado empleado) {
        TokenDTO token = empleadoService.login(empleado);
        return ResponseEntity.ok(token);
    }

    @GetMapping("/perfil/{legajo}")
    public ResponseEntity<Empleado> obtenerPerfil(@PathVariable Integer legajo) {
        Empleado empleado = empleadoService.obtenerPerfil(legajo);
        return ResponseEntity.ok(empleado);
    }
}
