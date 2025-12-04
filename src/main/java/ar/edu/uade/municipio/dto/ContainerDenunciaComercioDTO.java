package ar.edu.uade.municipio.dto;

import ar.edu.uade.municipio.entity.ComercioDenunciado;
import ar.edu.uade.municipio.entity.Denuncia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerDenunciaComercioDTO {
    private Denuncia denuncia;
    private ComercioDenunciado comercioDenunciado;
}
