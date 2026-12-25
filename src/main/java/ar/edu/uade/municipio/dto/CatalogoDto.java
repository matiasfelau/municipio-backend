package ar.edu.uade.municipio.dto;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface CatalogoDto {

    record Rubro(Integer idRubro, String descripcion) {
    }

    record Desperfecto(Integer idDesperfecto, String descripcion, Integer idRubro) {
    }

    /** La app declara horarios como {@code LocalTime}: no se mandan, porque un texto la rompería. */
    record Sitio(Integer idSitio, BigDecimal latitud, BigDecimal longitud, String descripcion) {
    }

    record SitioNuevo(
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitud,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitud,
            @NotBlank @Size(max = 200) String descripcion) {
    }

    record AltaSitio(@NotNull @Valid SitioNuevo sitio) {
    }
}
