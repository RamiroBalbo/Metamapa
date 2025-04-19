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

    //TODO: Rama: yo creo q esta bidireccionalidad no tiene sentido y es solo para que administrador acepte una denuncia, mas facil pasarle la coleccion y el hecho por parametro
    public void eliminarHechoDeColeccion() {
        coleccion.eliminarHecho(this);
    }
}
