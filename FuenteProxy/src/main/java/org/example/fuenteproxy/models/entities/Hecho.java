package org.example.fuenteproxy.models.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Hecho {
    @Id
    private Long id;

    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;

    public Hecho(Long id, String titulo, String descripcion, String categoria, Double lat, Double lon, LocalDate fecha) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
    }

    public Hecho() {
        //revisar, me lo exigia crud
    }
}
