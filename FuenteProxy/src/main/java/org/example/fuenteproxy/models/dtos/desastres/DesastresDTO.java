package org.example.fuenteproxy.models.dtos.desastres;

import lombok.Getter;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
public class DesastresDTO {
    Long id;
    String titulo;
    String descripcion;
    String categoria;
    Double latitud;
    Double longitud;
    ZonedDateTime fecha_hecho;

}
