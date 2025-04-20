package domain.filtros;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorCategoria extends Filtro {
    private String categoria;

    public FiltroPorCategoria(String categoria) {
        this.categoria = categoria;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getCategoria().equalsIgnoreCase(this.categoria)
                )
                .toList();
    }
}
