package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.AutenticacionDTO;
import ar.edu.uade.municipio.dto.AutenticacionFiltroDTO;
import ar.edu.uade.municipio.dto.AutenticacionReclamoDTO;
import ar.edu.uade.municipio.entity.MovimientoReclamo;
import ar.edu.uade.municipio.entity.Reclamo;
import ar.edu.uade.municipio.service.ImagenService;
import ar.edu.uade.municipio.service.ReclamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/reclamo")
public class ReclamoController {

    @Autowired
    private ReclamoService reclamoService;

    @Autowired
    private ImagenService imagenService;

    @PutMapping("/todos/{pagina}")
    public ResponseEntity<List<Reclamo>> obtenerReclamos(
            @PathVariable int pagina, 
            @RequestBody AutenticacionFiltroDTO request) {
        
        String tipoFiltro = request.getFiltro() != null ? request.getFiltro().getTipo() : null;
        String datoFiltro = request.getFiltro() != null ? request.getFiltro().getDato() : null;
        
        List<Reclamo> reclamos = reclamoService.obtenerReclamos(pagina, tipoFiltro, datoFiltro);
        return ResponseEntity.ok(reclamos);
    }

    @PutMapping("/particular/{id}")
    public ResponseEntity<Reclamo> obtenerReclamo(
            @PathVariable int id,
            @RequestBody AutenticacionDTO autenticacion) {
        
        Reclamo reclamo = reclamoService.obtenerReclamo(id);
        return ResponseEntity.ok(reclamo);
    }

    @PutMapping("/cantidadPaginas")
    public ResponseEntity<Integer> obtenerCantidadPaginas(@RequestBody AutenticacionFiltroDTO request) {
        String tipoFiltro = request.getFiltro() != null ? request.getFiltro().getTipo() : null;
        String datoFiltro = request.getFiltro() != null ? request.getFiltro().getDato() : null;
        
        Integer paginas = reclamoService.obtenerCantidadPaginas(tipoFiltro, datoFiltro);
        return ResponseEntity.ok(paginas);
    }

    @PostMapping("/nuevo")
    public ResponseEntity<Reclamo> crearReclamo(@RequestBody AutenticacionReclamoDTO request) {
        Reclamo reclamo = reclamoService.crearReclamo(request.getReclamo());
        return ResponseEntity.ok(reclamo);
    }

    @PostMapping("/subirImagenes/{idReclamo}")
    public ResponseEntity<Void> subirImagenes(
            @PathVariable Integer idReclamo,
            @RequestParam("image") List<MultipartFile> images) {
        
        imagenService.subirImagenes("RECLAMO", idReclamo, images);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/fotos/{idReclamo}")
    public ResponseEntity<List<String>> obtenerFotos(@PathVariable Integer idReclamo) {
        List<String> fotos = imagenService.obtenerImagenes("RECLAMO", idReclamo);
        return ResponseEntity.ok(fotos);
    }

    @GetMapping("/movimientos/{idReclamo}")
    public ResponseEntity<List<MovimientoReclamo>> obtenerMovimientos(@PathVariable Integer idReclamo) {
        List<MovimientoReclamo> movimientos = reclamoService.obtenerMovimientos(idReclamo);
        return ResponseEntity.ok(movimientos);
    }
}
