package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Reclamo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionReclamoDTO {
    private AutenticacionDTO autenticacion;
    private Reclamo reclamo;
}
