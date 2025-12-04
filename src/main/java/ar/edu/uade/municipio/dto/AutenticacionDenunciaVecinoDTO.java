package ar.edu.uade.municipio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutenticacionDenunciaVecinoDTO {
    private AutenticacionDTO autenticacion;
    private ContainerDenunciaVecinoDTO denuncia;
}
