package org.example.fuentedinamica.models.dtos.inputDTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@Data
//TODO: Esto luego se valida en la request
public class HechoInputDTO {
    @NotBlank
    private String titulo;

    @NotBlank
    @Size(min = 30, max = 500)
    private String descripcion;

    @NotBlank
    private String categoria;

    @NotBlank
    private LocalDate fechaDelAcontecimiento;

    @NotBlank
    private Double lat;

    @NotBlank
    private Double lon;

    private UUID idContribuyente;

    private MultimediaInputDTO inputMultimedia;
}
