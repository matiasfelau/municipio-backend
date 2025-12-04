package ar.edu.uade.municipio.controller;

import ar.edu.uade.municipio.dto.*;
import ar.edu.uade.municipio.entity.Denuncia;
import ar.edu.uade.municipio.entity.MovimientoDenuncia;
import ar.edu.uade.municipio.service.DenunciaService;
import ar.edu.uade.municipio.service.ImagenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/denuncia")
public class DenunciaController {

    @Autowired
    private DenunciaService denunciaService;

    @Autowired
    private ImagenService imagenService;

    @PutMapping("/todos/{pagina}")
    public ResponseEntity<List<Denuncia>> obtenerDenuncias(
            @PathVariable int pagina,
            @RequestBody AutenticacionDenunciaDTO request) {
        
        List<Denuncia> denuncias = denunciaService.obtenerDenuncias(pagina, request.getDocumento());
        return ResponseEntity.ok(denuncias);
    }

    @PutMapping("/particular/{id}")
    public ResponseEntity<Denuncia> obtenerDenuncia(
            @PathVariable int id,
            @RequestBody AutenticacionDTO autenticacion) {
        
        Denuncia denuncia = denunciaService.obtenerDenuncia(id);
        return ResponseEntity.ok(denuncia);
    }

    @PutMapping("/cantidadPaginas")
    public ResponseEntity<Integer> obtenerCantidadPaginas(@RequestBody AutenticacionDTO autenticacion) {
        Integer paginas = denunciaService.obtenerCantidadPaginas();
        return ResponseEntity.ok(paginas);
    }

    @PostMapping("/nueva-denuncia-vecino")
    public ResponseEntity<Denuncia> crearDenunciaVecino(@RequestBody AutenticacionDenunciaVecinoDTO request) {
        Denuncia denuncia = denunciaService.crearDenunciaVecino(
            request.getDenuncia().getDenuncia(),
            request.getDenuncia().getVecinoDenunciado()
        );
        return ResponseEntity.ok(denuncia);
    }

    @PostMapping("/nueva-denuncia-comercio")
    public ResponseEntity<Denuncia> crearDenunciaComercio(@RequestBody AutenticacionDenunciaComercioDTO request) {
        Denuncia denuncia = denunciaService.crearDenunciaComercio(
            request.getContainerDenunciaComercio().getDenuncia(),
            request.getContainerDenunciaComercio().getComercioDenunciado()
        );
        return ResponseEntity.ok(denuncia);
    }

    @GetMapping("/denunciado/{id}")
    public ResponseEntity<DenunciadoDTO> obtenerDenunciado(@PathVariable int id) {
        DenunciadoDTO denunciado = denunciaService.obtenerDenunciado(id);
        return ResponseEntity.ok(denunciado);
    }

    @GetMapping("/fotos/{idDenuncia}")
    public ResponseEntity<List<String>> obtenerFotos(@PathVariable Integer idDenuncia) {
        List<String> fotos = imagenService.obtenerImagenes("DENUNCIA", idDenuncia);
        return ResponseEntity.ok(fotos);
    }

    @GetMapping("/movimientos/{idDenuncia}")
    public ResponseEntity<List<MovimientoDenuncia>> obtenerMovimientos(@PathVariable Integer idDenuncia) {
        List<MovimientoDenuncia> movimientos = denunciaService.obtenerMovimientos(idDenuncia);
        return ResponseEntity.ok(movimientos);
    }
}
