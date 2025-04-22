package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public abstract class Filtro {
    public List<Hecho> aplicarFiltro(List<Hecho> hechos){
        return hechos.stream().filter(this::condicion).toList();
    }

    protected abstract boolean condicion(Hecho hecho);
}
