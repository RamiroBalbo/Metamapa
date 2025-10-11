package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class HechoMapaDTO {
    private Long latitud;
    private Long longitud;
    private String titulo;
    private String descripcion;
}

