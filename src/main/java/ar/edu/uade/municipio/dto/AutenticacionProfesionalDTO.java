package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Profesional;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionProfesionalDTO {
    private AutenticacionDTO autenticacion;
    private Profesional profesional;
}
