package domain.filtro;

import domain.datos.Etiquetas;
import domain.datos.Hecho;

import java.util.List;

public class FiltroPorEtiqueta extends Filtro {
    private String etiqueta;

    public FiltroPorEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getEtiquetas().contains(etiqueta);
    }
}
