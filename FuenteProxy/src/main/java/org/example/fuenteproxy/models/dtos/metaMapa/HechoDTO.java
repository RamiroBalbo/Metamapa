package org.example.fuenteproxy.models.dtos.metaMapa;

import domain.datos.Origen;
import domain.persona.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class HechoDTO {
    private Contribuyente contribuyente;
    private Origen origen;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;
    private LocalDate fechaDeCarga;
} // revisar
