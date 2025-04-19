package domain.datos;

import domain.filtros.Categorias;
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
    private Coleccion coleccion;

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

    //TODO: LUCIA: yo creo q esta bidireccionalidad no tiene sentido y es solo para que administrador acepte una denuncia, mas facil pasarle la coleccion y el hecho por parametro
    public void eliminarHechoDeColeccion() {
        coleccion.eliminarHecho(this);
    }
}
