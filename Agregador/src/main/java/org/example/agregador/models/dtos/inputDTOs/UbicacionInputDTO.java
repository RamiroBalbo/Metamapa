package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class UbicacionInputDTO {
    private UUID id;
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    private Double latitud;
    private Double longitud;
}