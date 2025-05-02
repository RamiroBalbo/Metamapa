package domain.filtro.FiltrosUtils;

import domain.datos.Hecho;

import java.util.List;

public class Filtro {
    public List<Hecho> aplicarFiltro(List<Hecho> hechos){
        return hechos.stream().filter(this::condicion).toList();
    }

    protected Boolean condicion(Hecho hecho) {
        return true;
    };
}
