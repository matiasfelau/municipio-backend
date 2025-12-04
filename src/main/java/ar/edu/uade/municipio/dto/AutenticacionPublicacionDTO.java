package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Publicacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionPublicacionDTO {
    private AutenticacionDTO autenticacion;
    private Publicacion publicacion;
}
