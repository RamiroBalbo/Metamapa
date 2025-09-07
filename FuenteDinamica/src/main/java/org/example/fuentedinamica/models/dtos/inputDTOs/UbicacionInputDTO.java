package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;

Ge
@Data
public class UbicacionDTO {
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    private Double latitud;
    private Double longitud;
}
