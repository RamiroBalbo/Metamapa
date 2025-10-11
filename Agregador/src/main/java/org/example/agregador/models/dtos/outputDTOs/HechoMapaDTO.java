package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@NoArgsConstructor
@Data
public class HechoMapaDTO {
    private Long latitud;
    private Long longitud;
    private String titulo;
    private String descripcion;
}
