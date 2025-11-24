package org.example.agregador.models.dtos.outputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class HechoMapaDTO {
    private String titulo;
    private UUID id;
    private Long latitud;
    private Long longitud;
}
