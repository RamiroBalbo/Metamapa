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
    //private Categoria categoria; //TODO: Fijarse este atributo
    private Ubicacion ubicacion;
    private LocalDate fecha;
    private  Origen origen;
    private List<Solicitud> denuncias;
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

    public void agregarDenuncia(Solicitud denuncia){
        denuncias.add(denuncia);
    }

    public void eliminarHechoDeColeccion() {
        coleccion.removerHecho(this);
    }
}
