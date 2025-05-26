package org.example.fuenteproxy.models.dtos.output;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class HechoOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;
}
