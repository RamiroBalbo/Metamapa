package org.example.fuenteproxy.models.dtos.desastres;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DesastresDTO {
    Long id;
    String titulo;
    String descripcion;
    String categoria;
    Double latitud;
    Double longitud;
    LocalDate fecha_hecho;

}
