package domain.filtros;

import domain.datos.Coleccion;
import domain.datos.Hecho;

import java.util.List;

public abstract class Filtro {
    public abstract List<Hecho> aplicarFiltro(List<Hecho> hechos);

    public List<Hecho> aplicarFiltros(List<Filtro> filtros, List<Hecho> hechos) {

        filtros.stream().reduce(hechosInicial, (hechos, filtro) -> filtro.aplicarFiltro(hechos), (h1, h2) -> h1);
    }
}
