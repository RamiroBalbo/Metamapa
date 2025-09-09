package org.example.agregador.models.dtos.inputDTOs;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter

public class HechoEstaticoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private ZonedDateTime fecha;

}
