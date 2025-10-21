package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class UbicacionDinamicaDTO {
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
}