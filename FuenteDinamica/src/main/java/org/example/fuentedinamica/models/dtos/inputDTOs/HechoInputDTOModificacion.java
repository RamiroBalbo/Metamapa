package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.Multimedia;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Data
public class HechoInputDTOModificacion {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private LocalDate fechaDelAcontecimiento;
    private Long lat;
    private Long lon;
    private UUID idContribuyente;
    private MultimediaInputDTO multimedia;
}
