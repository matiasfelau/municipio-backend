package ar.edu.uade.municipio.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface EmpleadoDto {

    record Credencial(@NotNull Integer legajo, @Size(max = 200) String password) {
    }

    record Perfil(Integer legajo, String nombre, String apellido, String documento, String sector) {
    }
}
