package ar.edu.uade.municipio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public interface VecinoDto {

    /** El mismo cuerpo sirve para registrarse, ingresar, cambiar la contraseña y recuperarla. */
    record Credencial(
            @Size(max = 20) String documento,
            @Size(max = 200) String password,
            @Email @Size(max = 254) String email) {
    }

    record Perfil(String nombre, String apellido, String documento, String email) {
    }
}
