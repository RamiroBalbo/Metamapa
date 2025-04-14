package domain.filtros;

import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.util.List;

public class FiltroPorEtiqueta extends Filtro {
    private Etiquetas etiqueta;

    public FiltroPorEtiqueta(Visualizador visualizador, Etiquetas etiqueta) {
        this.etiqueta = etiqueta;

        visualizador.agregarFiltro(this);    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream().filter(hecho -> hecho.getEtiqueta() == etiqueta).toList();
    }
}
