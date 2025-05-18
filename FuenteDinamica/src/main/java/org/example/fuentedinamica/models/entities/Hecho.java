package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class Hecho {
    private Long id;
    private Contribuyente contribuyente;
    private Origen origen;
    private List<String> etiquetas;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Long lat;
    private Long lon;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Boolean hechoDenunciado;
}