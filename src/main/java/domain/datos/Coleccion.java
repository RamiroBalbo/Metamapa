package domain.datos;

import domain.Fuente.Fuente;
import domain.filtros.Filtro;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Coleccion {
    private String titulo;
    private String descripcion;
    @Getter
    private List<Hecho> hechos;
    private Fuente fuente;
    private List<Filtro> criteriosDePertenencia;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
    }

    public void agregar(List<Hecho> hechos){
        this.hechos.addAll(hechos);
    }

    public void agregar(Hecho hecho){
        this.hechos.add(hecho);
    }

    public void remover(Hecho hecho) {
        hechos.remove(hecho);
    }

    public void aplicarCriterioSegun(Fuente fuente) {
        List<Hecho> hechosInicial = fuente.importarHechos(); // Lista de hechos inicial

        List<Hecho> hechosSegunCriterio = criteriosDePertenencia.stream().reduce(hechosInicial, (hechos, filtro) -> filtro.aplicarFiltro(hechos), (h1, h2) -> h1);

        agregar(hechosSegunCriterio);
    }
}
