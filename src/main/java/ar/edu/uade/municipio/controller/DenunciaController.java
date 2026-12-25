package ar.edu.uade.municipio.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.uade.municipio.dto.DenunciaDto;
import ar.edu.uade.municipio.dto.MovimientoDto;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.service.DenunciaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/denuncia")
@PreAuthorize("hasRole('VECINO')")
public class DenunciaController {

    private final DenunciaService denuncias;

    public DenunciaController(DenunciaService denuncias) {
        this.denuncias = denuncias;
    }

    @PutMapping("/todos/{pagina}")
    public List<DenunciaDto.Respuesta> todos(@AuthenticationPrincipal Sesion sesion, @PathVariable int pagina,
            @RequestBody DenunciaDto.Busqueda busqueda) {
        return denuncias.listar(sesion, busqueda.documento(), pagina);
    }

    @PutMapping("/cantidadPaginas")
    public int cantidadPaginas(@AuthenticationPrincipal Sesion sesion) {
        return denuncias.paginas(sesion);
    }

    @PutMapping("/particular/{id}")
    public DenunciaDto.Respuesta particular(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return denuncias.buscar(sesion, id);
    }

    @PostMapping("/nueva-denuncia-vecino")
    public DenunciaDto.Respuesta nuevaContraVecino(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody DenunciaDto.AltaContraVecino alta) {
        return denuncias.denunciarVecino(sesion, alta.denuncia());
    }

    @PostMapping("/nueva-denuncia-comercio")
    public DenunciaDto.Respuesta nuevaContraComercio(@AuthenticationPrincipal Sesion sesion,
            @Valid @RequestBody DenunciaDto.AltaContraComercio alta) {
        return denuncias.denunciarComercio(sesion, alta.containerDenunciaComercio());
    }

    @GetMapping("/denunciado/{id}")
    public DenunciaDto.Denunciado denunciado(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return denuncias.denunciado(sesion, id);
    }

    @GetMapping("/fotos/{id}")
    public List<String> fotos(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return denuncias.fotos(sesion, id);
    }

    @GetMapping("/movimientos/{id}")
    public List<MovimientoDto> movimientos(@AuthenticationPrincipal Sesion sesion, @PathVariable Integer id) {
        return denuncias.movimientos(sesion, id);
    }
}
