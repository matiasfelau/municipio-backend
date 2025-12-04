package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.AutenticacionDTO;
import ar.edu.uade.municipio.dto.AutenticacionPublicacionDTO;
import ar.edu.uade.municipio.entity.Publicacion;
import ar.edu.uade.municipio.service.PublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/publicaciones")
public class PublicacionController {

    @Autowired
    private PublicacionService publicacionService;

    @PutMapping("/{pagina}")
    public ResponseEntity<List<Publicacion>> obtenerPublicaciones(
            @PathVariable int pagina,
            @RequestBody AutenticacionDTO autenticacion) {
        
        List<Publicacion> publicaciones = publicacionService.obtenerPublicaciones(pagina);
        return ResponseEntity.ok(publicaciones);
    }

    @PutMapping("/cantidadPaginas")
    public ResponseEntity<Integer> obtenerCantidadPaginas(@RequestBody AutenticacionDTO autenticacion) {
        Integer paginas = publicacionService.obtenerCantidadPaginas();
        return ResponseEntity.ok(paginas);
    }

    @PostMapping("/nuevaPublicacion")
    public ResponseEntity<Publicacion> crearPublicacion(@RequestBody AutenticacionPublicacionDTO request) {
        Publicacion publicacion = publicacionService.crearPublicacion(request.getPublicacion());
        return ResponseEntity.ok(publicacion);
    }
}
