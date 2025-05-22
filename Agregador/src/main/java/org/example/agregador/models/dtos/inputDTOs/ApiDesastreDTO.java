package org.example.agregador.models.dtos.inputDTOs;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class ApiDesastreDTO {
    String titulo;
    String descripcion;
    String categoria;
    Double latitud;
    Double longitud;
    LocalDate fecha_hecho;

}
