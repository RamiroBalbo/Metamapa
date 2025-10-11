package org.example.agregador.models.dtos.outputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class HechoMapaDTO {
    private String titulo;
    private String descripcion;
    private Long latitud;
    private Long longitud;
}
