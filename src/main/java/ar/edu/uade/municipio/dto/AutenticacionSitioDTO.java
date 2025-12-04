package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Sitio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionSitioDTO {
    private AutenticacionDTO autenticacion;
    private Sitio sitio;
}
