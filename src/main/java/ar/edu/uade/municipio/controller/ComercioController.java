package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.AutenticacionComercioDTO;
import ar.edu.uade.municipio.dto.AutenticacionDTO;
import ar.edu.uade.municipio.entity.Comercio;
import ar.edu.uade.municipio.service.ComercioService;
import ar.edu.uade.municipio.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comercio")
public class ComercioController {

    @Autowired
    private ComercioService comercioService;

    @Autowired
    private ImagenService imagenService;

    @PutMapping("/todos/{pagina}")
    public ResponseEntity<List<Comercio>> obtenerComercios(
            @PathVariable int pagina,
            @RequestBody AutenticacionDTO autenticacion) {
        
        List<Comercio> comercios = comercioService.obtenerComercios(pagina);
        return ResponseEntity.ok(comercios);
    }

    @PutMapping("/cantidadPaginas")
    public ResponseEntity<Integer> obtenerCantidadPaginas(@RequestBody AutenticacionDTO autenticacion) {
        Integer paginas = comercioService.obtenerCantidadPaginas();
        return ResponseEntity.ok(paginas);
    }

    @PutMapping("/particular/{id}")
    public ResponseEntity<Comercio> obtenerComercio(
            @PathVariable int id,
            @RequestBody AutenticacionDTO autenticacion) {
        
        Comercio comercio = comercioService.obtenerComercio(id);
        return ResponseEntity.ok(comercio);
    }

    @GetMapping("/fotos/{idComercio}")
    public ResponseEntity<List<String>> obtenerFotos(@PathVariable Integer idComercio) {
        List<String> fotos = imagenService.obtenerImagenes("COMERCIO", idComercio);
        return ResponseEntity.ok(fotos);
    }

    @PostMapping("/nuevo")
    public ResponseEntity<Comercio> crearComercio(@RequestBody AutenticacionComercioDTO request) {
        Comercio comercio = comercioService.crearComercio(request.getComercio());
        return ResponseEntity.ok(comercio);
    }

    @PutMapping("/propios/{documentoVecino}")
    public ResponseEntity<List<Comercio>> obtenerComerciosPorVecino(
            @PathVariable String documentoVecino,
            @RequestBody AutenticacionDTO autenticacion) {
        
        List<Comercio> comercios = comercioService.obtenerComerciosPorVecino(documentoVecino);
        return ResponseEntity.ok(comercios);
    }
}
