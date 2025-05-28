package org.example.agregador.models.dtos.inputDTOs;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class HechoEstaticoOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;


    public HechoEstaticoOutputDTO(String titulo, String descripcion, String categoria, Double lat, Double lon, LocalDate fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
    }
}
