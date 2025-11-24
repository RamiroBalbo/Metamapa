package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Getter
@NoArgsConstructor
public class CriterioStringDTO {
    private String categoria;
    private String etiqueta;
    private String origen;
}