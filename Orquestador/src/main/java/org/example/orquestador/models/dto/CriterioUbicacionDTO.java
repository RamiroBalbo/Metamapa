package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Getter
@NoArgsConstructor
public class CriterioUbicacionDTO {
    private String Provincia;
    private String Municipio;
    private String Ciudad;

}