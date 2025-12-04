package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Comercio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionComercioDTO {
    private AutenticacionDTO autenticacion;
    private Comercio comercio;
}
