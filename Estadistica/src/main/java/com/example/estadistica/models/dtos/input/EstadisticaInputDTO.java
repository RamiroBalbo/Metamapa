package com.example.estadistica.models.dtos.input;

import lombok.Data;
import lombok.Getter;

import java.time.ZonedDateTime;

@Getter
@Data
public class EstadisticaInputDTO {
    private String nombre;
    private Long cantidad;
}
