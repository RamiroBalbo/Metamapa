package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public abstract class Filtro {
    public abstract List<Hecho> aplicarFiltro(List<Hecho> hechos);
}
