package domain.datos;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Coleccion {
    private String titulo;
    private String descripcion;
    @Getter
    private List<Hecho> hechos;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
    }

    public void agregarHecho(Hecho hecho){
        hechos.add(hecho);
    }


    public void eliminarHecho(Hecho hecho) {
        hechos.remove(hecho);
    }

    public List<Hecho> getHechosFiltrados() {
        return hechos;
    }

}
