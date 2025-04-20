package domain.datos;

import domain.Fuente.Fuente;
import domain.filtros.Filtro;
import lombok.Getter;
import lombok.Setter;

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

    private void agregar(List<Hecho> hechos){
        this.hechos.addAll(hechos);
    }

    public void agregar(Filtro filtro) {
        this.criteriosDePertenencia.add(filtro);
    }

    public void remover(Hecho hecho) {
        this.hechos.remove(hecho);
    }

    public void agregarHechosSegunCriterio(Fuente fuente) {
        List<Hecho> hechosInicial = fuente.importarHechos(); // Lista de hechos inicial

        List<Hecho> hechosSegunCriterio = criteriosDePertenencia.stream().reduce(hechosInicial, (hechos, filtro) -> filtro.aplicarFiltro(hechos), (h1, h2) -> h1);

        agregar(hechosSegunCriterio);
    }
}
