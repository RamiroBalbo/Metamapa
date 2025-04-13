package domain.datos;

import java.util.List;

public class Coleccion {
    private String titulo;
    private String descripcion;
    private List<Hecho> hechos;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public Coleccion(String titulo, String descripcion, List<Hecho> hechos) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = hechos;
    }

    public void removerHecho(Hecho hecho) {
        hechos.remove(hecho);
    }

    public List<Hecho> getHechosFiltrados() {
        return hechos;
    }

    public List<Hecho> getHechos() {
        return hechos;
    }

}
