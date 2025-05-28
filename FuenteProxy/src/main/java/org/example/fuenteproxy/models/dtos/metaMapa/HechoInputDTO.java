package org.example.fuenteproxy.models.dtos.metaMapa;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;
} // revisar
