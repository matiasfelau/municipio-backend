package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.CredencialVecinoDTO;
import ar.edu.uade.municipio.dto.TokenDTO;
import ar.edu.uade.municipio.entity.Vecino;
import ar.edu.uade.municipio.service.VecinoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/vecino")
public class VecinoController {

    @Autowired
    private VecinoService vecinoService;

    @PostMapping("/registro")
    public ResponseEntity<Boolean> registrarVecino(@RequestBody CredencialVecinoDTO credencial) {
        Boolean resultado = vecinoService.registrarVecino(credencial);
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/ingreso")
    public ResponseEntity<TokenDTO> login(@RequestBody CredencialVecinoDTO credencial) {
        TokenDTO token = vecinoService.login(credencial);
        return ResponseEntity.ok(token);
    }

    @GetMapping("/confirmar-primer-ingreso/{documento}")
    public ResponseEntity<Boolean> confirmarPrimerIngreso(@PathVariable String documento) {
        Boolean confirmado = vecinoService.confirmarPrimerIngreso(documento);
        return ResponseEntity.ok(confirmado);
    }

    @PutMapping("/primer-ingreso")
    public ResponseEntity<Boolean> modificarPassword(@RequestBody CredencialVecinoDTO credencial) {
        Boolean resultado = vecinoService.modificarPassword(credencial);
        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/recuperacion")
    public ResponseEntity<Boolean> recuperarPassword(@RequestBody CredencialVecinoDTO credencial) {
        Boolean resultado = vecinoService.recuperarPassword(credencial);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/perfil/{documento}")
    public ResponseEntity<Vecino> obtenerPerfil(@PathVariable String documento) {
        Vecino vecino = vecinoService.obtenerPerfil(documento);
        return ResponseEntity.ok(vecino);
    }
}
