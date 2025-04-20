package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.util.List;

public class FiltrosPorCategoria extends Filtro {
    private String categoria;

    public FiltrosPorCategoria(String categoria) {
        this.categoria = categoria;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream().filter(hecho -> hecho.getCategoria().equalsIgnoreCase(categoria)).toList();
    }
}
