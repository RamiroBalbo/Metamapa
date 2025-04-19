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
    private Categorias categoria;//enum no string
    private Ubicacion ubicacion;
    private LocalDate fecha;
    private LocalDate fechaDeCarga;
    private Origen origen;
    private Coleccion coleccion;

    @Setter
    private Etiquetas etiqueta;

    public Hecho(Contribuyente contribuyente, String titulo, String descripcion, Ubicacion ubicacion, LocalDate fecha, Origen origen) {
        this.contribuyente = contribuyente;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.fecha = fecha;
        this.origen = origen;
    }

    public void eliminarHechoDeColeccion() {
        coleccion.removerHecho(this);
    }
}
