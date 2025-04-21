package domain.filtro;

import domain.datos.Etiquetas;
import domain.datos.Hecho;

import java.util.List;

public class FiltroPorEtiqueta extends Filtro {
    private String etiqueta;

    public FiltroPorEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream()
                .filter(hecho -> hecho.getEtiquetas() != null && hecho.getEtiquetas().contains(etiqueta))
                .toList();
    }
}
