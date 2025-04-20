package domain.datos;

import domain.persona.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class Hecho {
    private Contribuyente contribuyente;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Float lat;
    private Float lon;
    private LocalDate fecha;
    private LocalDate fechaDeCarga;
    private Origen origen;

    @Setter
    private Etiquetas etiqueta;

    public Hecho(Contribuyente contribuyente, String titulo, String descripcion, Float lat, Float lon, LocalDate fecha, Origen origen) {
        this.contribuyente = contribuyente;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
        this.origen = origen;
    }

    public Hecho(String titulo, String descripcion, String categoria, Float lat, Float lon, LocalDate fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
    }
}
