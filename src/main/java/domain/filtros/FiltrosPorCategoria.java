package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;
import domain.filtros.Categorias;

import java.util.List;

public class FiltrosPorCategoria extends Filtro {
    private Categorias categoria;

    public FiltrosPorCategoria(Visualizador visualizador, Categorias categoria) {
        this.categoria = categoria;
        visualizador.agregarFiltro(this);
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream().filter(hecho -> hecho.getCategoria() == categoria).toList();
    }
}
