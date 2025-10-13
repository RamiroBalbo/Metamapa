package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
@Data
public class HechoMapaDTO {
    private Long latitud;
    private Long longitud;
    private String titulo;
    private UUID id;
}

