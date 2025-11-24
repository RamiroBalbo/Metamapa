package org.example.fuenteproxy.models.dtos.desastres;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Data
@Setter
@Getter
public class DesastresDTO {
    String titulo;
    String descripcion;
    String categoria;
    Double latitud;
    Double longitud;
    ZonedDateTime fecha_hecho;
    ZonedDateTime created_at;
    ZonedDateTime updated_at;
}
