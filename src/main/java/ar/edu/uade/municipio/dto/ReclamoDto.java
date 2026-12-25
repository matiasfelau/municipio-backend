package ar.edu.uade.municipio.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface ReclamoDto {

    record Filtro(String tipo, String dato) {
    }

    record Busqueda(Filtro filtro) {
    }

    /** El estado que manda la app no se lee: un reclamo siempre nace como {@code Nuevo}. */
    record Nuevo(
            @NotBlank @Size(max = 5000) String descripcion,
            String documento,
            @NotNull Integer idSitio,
            @NotNull Integer idDesperfecto) {
    }

    record Alta(@NotNull @Valid Nuevo reclamo) {
    }

    record Respuesta(
            Integer idReclamo,
            String descripcion,
            String estado,
            String documento,
            Integer idSitio,
            Integer idDesperfecto) {
    }
}
