package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.Denuncia;
import ar.edu.uade.municipio.entity.VecinoDenunciado;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerDenunciaVecinoDTO {
    private Denuncia denuncia;
    private VecinoDenunciado vecinoDenunciado;
}
