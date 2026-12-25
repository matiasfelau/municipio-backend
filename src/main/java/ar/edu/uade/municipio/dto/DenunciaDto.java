package ar.edu.uade.municipio.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface DenunciaDto {

    record Busqueda(String documento) {
    }

    /** La descripción puede llegar vacía: la app no la exige. */
    record Datos(
            @NotNull @Size(max = 5000) String descripcion,
            @NotNull @AssertTrue Boolean aceptarResponsabilidad,
            String documento,
            List<String> fileStrings) {
    }

    record VecinoDenunciado(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Size(max = 120) String apellido,
            @NotBlank @Size(max = 200) String direccion) {
    }

    record ComercioDenunciado(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Size(max = 200) String direccion) {
    }

    record ContraVecino(
            @NotNull @Valid Datos denuncia,
            @NotNull @Valid VecinoDenunciado vecinoDenunciado) {
    }

    record ContraComercio(
            @NotNull @Valid Datos denuncia,
            @NotNull @Valid ComercioDenunciado comercioDenunciado) {
    }

    record AltaContraVecino(@NotNull @Valid ContraVecino denuncia) {
    }

    record AltaContraComercio(@NotNull @Valid ContraComercio containerDenunciaComercio) {
    }

    record Respuesta(
            Integer idDenuncia,
            String descripcion,
            String estado,
            Boolean aceptarResponsabilidad,
            String documento) {
    }

    record Denunciado(String denunciado) {
    }
}
