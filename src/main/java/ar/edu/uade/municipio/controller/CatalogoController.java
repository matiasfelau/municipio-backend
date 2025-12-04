package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.AutenticacionDTO;
import ar.edu.uade.municipio.dto.AutenticacionSitioDTO;
import ar.edu.uade.municipio.entity.Desperfecto;
import ar.edu.uade.municipio.entity.Sector;
import ar.edu.uade.municipio.entity.Sitio;
import ar.edu.uade.municipio.service.CatalogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CatalogoController {

    @Autowired
    private CatalogoService catalogoService;

    @PutMapping("/rubro/todos")
    public ResponseEntity<List<Sector>> obtenerSectores(@RequestBody AutenticacionDTO autenticacion) {
        List<Sector> sectores = catalogoService.obtenerSectores();
        return ResponseEntity.ok(sectores);
    }

    @PutMapping("/desperfecto/todos")
    public ResponseEntity<List<Desperfecto>> obtenerDesperfectos(@RequestBody AutenticacionDTO autenticacion) {
        List<Desperfecto> desperfectos = catalogoService.obtenerDesperfectos();
        return ResponseEntity.ok(desperfectos);
    }

    @PutMapping("/sitio/todos")
    public ResponseEntity<List<Sitio>> obtenerSitios(@RequestBody AutenticacionDTO autenticacion) {
        List<Sitio> sitios = catalogoService.obtenerSitios();
        return ResponseEntity.ok(sitios);
    }

    @GetMapping("/sitio/particular/{idSitio}")
    public ResponseEntity<Sitio> obtenerSitio(@PathVariable Integer idSitio) {
        Sitio sitio = catalogoService.obtenerSitio(idSitio);
        return ResponseEntity.ok(sitio);
    }

    @PostMapping("/sitio/nuevo")
    public ResponseEntity<Integer> crearSitio(@RequestBody AutenticacionSitioDTO request) {
        Integer idSitio = catalogoService.crearSitio(request.getSitio());
        return ResponseEntity.ok(idSitio);
    }
}
