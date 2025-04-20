package domain.filtro;

import domain.datos.Etiquetas;
import domain.datos.Hecho;

import java.util.List;

public class FiltroPorEtiqueta extends Filtro {
    private Etiquetas etiqueta;

    public FiltroPorEtiqueta(Etiquetas etiqueta) {
        this.etiqueta = etiqueta;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getEtiqueta() == this.etiqueta
                )
                .toList();
    }
}
