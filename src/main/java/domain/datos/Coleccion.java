package domain.datos;

import domain.filtro.FiltrosUtils.Filtro;
import domain.fuente.FuenteEstatica;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Coleccion {
    private String titulo;
    private String descripcion;
    private List<Hecho> hechos;
    private FuenteEstatica fuente;
    private List<Filtro> criteriosDePertenencia;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
        this.criteriosDePertenencia = new ArrayList<Filtro>();
    }

}
