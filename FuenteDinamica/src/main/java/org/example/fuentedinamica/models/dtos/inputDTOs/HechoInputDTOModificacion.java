package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Data
public class HechoInputDTOModificacion {
    private Long id;
    private Long idContribuyente;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private Long lat;
    private Long lon;
}
