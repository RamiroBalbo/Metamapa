package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.time.ZonedDateTime;

@Data
@Getter
public class HechoProxyDTO {
    String titulo;
    String descripcion;
    String categoria;
    Double lat;
    Double lon;
    ZonedDateTime fechaDeAcontecimiento;

}
