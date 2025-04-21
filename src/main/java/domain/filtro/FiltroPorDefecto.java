package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorDefecto extends Filtro {
    public List<Hecho> aplicarFiltro(List<Hecho> hechos){
        return hechos;
    };
}
