package org.example.agregador.models.dtos.inputDTOs.criteriosDTOs;

import lombok.Data;
import lombok.Getter;

import java.time.LocalDate;
import java.time.ZonedDateTime;

@Getter
@Data
public class CriterioFechaDTO extends CriterioDTO {
    private ZonedDateTime fechaInicio;
    private ZonedDateTime fechaFin;

    public CriterioFechaDTO() {

    }

    public CriterioFechaDTO(ZonedDateTime fechaInicio, ZonedDateTime fechaFin) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
}
