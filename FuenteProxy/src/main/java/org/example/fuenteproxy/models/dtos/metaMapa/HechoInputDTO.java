package org.example.fuenteproxy.models.dtos.metaMapa;

import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
@Setter

public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private ZonedDateTime fecha;

    public HechoInputDTO(String titulo, String descripcion, String categoria, Double lat, Double lon, ZonedDateTime fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
    }
} // revisar
