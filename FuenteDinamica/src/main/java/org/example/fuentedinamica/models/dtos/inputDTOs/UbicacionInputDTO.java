package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class UbicacionInputDTO {
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    // El contribuyente no concoe la altitud y longitud exacta
    // private Double latitud;
    // private Double longitud;
}
