package ar.edu.uade.municipio.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface PublicacionDto {

    /** La fecha que manda la app no se lee: la pone el servidor. */
    record Nueva(
            @NotBlank @Size(max = 120) String titulo,
            @NotNull @Size(max = 5000) String descripcion,
            @NotBlank String autor,
            List<String> imageUris) {
    }

    record Alta(@NotNull @Valid Nueva publicacion) {
    }

    record Respuesta(
            Integer id,
            String titulo,
            String descripcion,
            String autor,
            @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fecha,
            List<String> imageUris) {
    }
}
