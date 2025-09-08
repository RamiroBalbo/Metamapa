package org.example.agregador.models.dtos.inputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    public UbicacionInputDTO(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.calle = null;
        this.altura = null;
        this.municipio = null;
        this.provincia = null;
        this.ciudad = null;
    }
}