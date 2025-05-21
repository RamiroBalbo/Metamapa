package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Setter
public class HechoOutputDTO {
    private Long id;
    private Long idContribuyente;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Long lat;
    private Long lon;

}
