package ar.edu.uade.municipio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionDenunciaDTO {
    private AutenticacionDTO autenticacion;
    private String documento;
}
