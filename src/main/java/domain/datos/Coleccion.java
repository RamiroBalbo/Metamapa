package domain.datos;

import domain.filtro.Filtro;
import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Coleccion {
    private String titulo;
    private String descripcion;
    private List<Hecho> hechos;
    private List<Filtro> criteriosDePertenencia;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
        List<Filtro> criteriosDePertenencia = new ArrayList<>();
    }

    public void agregar(List<Hecho> hechos){
        this.hechos.addAll(hechos);
    }

    public void agregar(Filtro filtro) {
        this.criteriosDePertenencia.add(filtro);
    }

    public void remover(Hecho hecho) {
        this.hechos.remove(hecho);
    }

}
