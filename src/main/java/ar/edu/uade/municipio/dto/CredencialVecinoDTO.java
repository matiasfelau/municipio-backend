package ar.edu.uade.municipio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CredencialVecinoDTO {
    private String documento;
    private String password;
    private String email;
}
