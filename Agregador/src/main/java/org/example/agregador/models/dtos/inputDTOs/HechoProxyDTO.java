package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Data
@Getter
public class HechoProxyDTO {
    String titulo;
    String descripcion;
    String categoria;
    Double latitud;
    Double longitud;
    ZonedDateTime fecha_hecho;

}
