package ar.edu.uade.municipio.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ar.edu.uade.municipio.dto.MovimientoDto;
import ar.edu.uade.municipio.dto.ReclamoDto;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.ReclamoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/reclamo")
public class ReclamoController {

    private final ReclamoService reclamos;

    public ReclamoController(ReclamoService reclamos) {
        this.reclamos = reclamos;
    }

    @PutMapping("/todos/{pagina}")
    public List<ReclamoDto.Respuesta> todos(@AuthenticationPrincipal Sesion sesion, @PathVariable int pagina,
            @RequestBody ReclamoDto.Busqueda busqueda) {
        return reclamos.listar(sesion, busqueda.filtro(), pagina);
    }

    @PutMapping("/cantidadPaginas")
    public int cantidadPaginas(@AuthenticationPrincipal Sesion sesion, @RequestBody ReclamoDto.Busqueda busqueda) {
        return reclamos.paginas(sesion, busqueda.filtro());
    }

    @PutMapping("/particular/{id}")
    public ReclamoDto.Respuesta particular(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return reclamos.buscar(sesion, id);
    }

    @PostMapping("/nuevo")
    @ResponseStatus(HttpStatus.CREATED)
    public ReclamoDto.Respuesta nuevo(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody ReclamoDto.Alta alta) {
        return reclamos.crear(sesion, alta.reclamo());
    }

    @PostMapping("/subirImagenes/{id}")
    public void subirImagenes(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id,
            @RequestPart("images") List<MultipartFile> images) throws IOException {
        List<byte[]> contenidos = new ArrayList<>();
        for (MultipartFile imagen : images) {
            contenidos.add(imagen.getBytes());
        }
        reclamos.adjuntar(sesion, id, contenidos);
    }

    @GetMapping("/fotos/{id}")
    public List<String> fotos(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return reclamos.fotos(sesion, id);
    }

    @GetMapping("/movimientos/{id}")
    public List<MovimientoDto> movimientos(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return reclamos.movimientos(sesion, id);
    }
}
