package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;
import org.example.agregador.models.entities.Origen;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Setter
public class HechoOutputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Double lat;
    private Double lon;
    private Origen origen;

}
