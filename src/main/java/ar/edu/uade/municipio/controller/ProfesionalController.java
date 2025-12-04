package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.AutenticacionDTO;
import ar.edu.uade.municipio.dto.AutenticacionProfesionalDTO;
import ar.edu.uade.municipio.entity.Profesional;
import ar.edu.uade.municipio.service.ProfesionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profesionales")
public class ProfesionalController {

    @Autowired
    private ProfesionalService profesionalService;

    @PutMapping("/todos/{pagina}")
    public ResponseEntity<List<Profesional>> obtenerTodos(
            @PathVariable int pagina,
            @RequestBody AutenticacionDTO autenticacion) {
        
        List<Profesional> profesionales = profesionalService.obtenerTodos(pagina);
        return ResponseEntity.ok(profesionales);
    }

    @PutMapping("/cantidad-paginas")
    public ResponseEntity<Integer> obtenerCantidadPaginas(@RequestBody AutenticacionDTO autenticacion) {
        Integer paginas = profesionalService.obtenerCantidadPaginas();
        return ResponseEntity.ok(paginas);
    }

    @PostMapping("/nuevo")
    public ResponseEntity<Profesional> crearProfesional(@RequestBody AutenticacionProfesionalDTO request) {
        Profesional profesional = profesionalService.crearProfesional(request.getProfesional());
        return ResponseEntity.ok(profesional);
    }
}
