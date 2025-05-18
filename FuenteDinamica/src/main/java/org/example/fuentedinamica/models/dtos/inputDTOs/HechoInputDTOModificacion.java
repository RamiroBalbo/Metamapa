package org.example.fuentedinamica.models.dtos.inputDTOs;

import java.time.LocalDate;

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
