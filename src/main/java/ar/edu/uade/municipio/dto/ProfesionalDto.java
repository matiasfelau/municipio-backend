package ar.edu.uade.municipio.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface ProfesionalDto {

    record Nuevo(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank String rubro,
            @NotNull @Size(max = 5000) String descripcion,
            @NotNull @Size(max = 200) String direccion,
            @NotNull Integer telefono,
            @NotBlank @Email @Size(max = 254) String email,
            @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitud,
            @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitud,
            @NotNull LocalTime inicioJornada,
            @NotNull LocalTime finJornada,
            String documento,
            List<String> images) {
    }

    record Alta(@NotNull @Valid Nuevo profesional) {
    }

    record Respuesta(
            String nombre,
            String rubro,
            String descripcion,
            String direccion,
            Integer telefono,
            String email,
            BigDecimal latitud,
            BigDecimal longitud,
            @JsonFormat(pattern = "HH:mm") LocalTime inicioJornada,
            @JsonFormat(pattern = "HH:mm") LocalTime finJornada,
            String documento,
            List<String> images) {
    }
}
