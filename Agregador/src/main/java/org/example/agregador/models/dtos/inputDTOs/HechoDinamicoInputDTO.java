package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Getter
public class HechoDinamicoInputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Double lat;
    private Double lon;
    private UUID idContribuyente;
    private UUID idMultimedia;

}
