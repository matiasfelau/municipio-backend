package ar.edu.uade.municipio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiltroDTO {
    private String tipo;
    private String dato;
}
