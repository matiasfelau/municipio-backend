package ar.edu.uade.municipio.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface ComercioDto {

    record Nuevo(
            @NotBlank @Size(max = 120) String nombre,
            String documento,
            @NotNull @Size(max = 200) String direccion,
            @NotNull @Size(max = 5000) String descripcion,
            @NotNull Integer telefono,
            @NotNull LocalTime apertura,
            @NotNull LocalTime cierre,
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitud,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitud,
            List<String> images) {
    }

    record Alta(@NotNull @Valid Nuevo comercio) {
    }

    record Respuesta(
            Integer idComercio,
            String nombre,
            String documento,
            String direccion,
            String descripcion,
            Integer telefono,
            @JsonFormat(pattern = "HH:mm") LocalTime apertura,
            @JsonFormat(pattern = "HH:mm") LocalTime cierre,
            BigDecimal latitud,
            BigDecimal longitud) {
    }
}
