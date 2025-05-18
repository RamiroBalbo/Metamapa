package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Setter
@Getter
public class HechoInputDTOCreacion {
    private Long idContribuyente;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private Long lat;
    private Long lon;
}
