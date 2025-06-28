package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

import java.util.List;

@Getter
public class FiltroPorEtiqueta extends Filtro {
    private String etiqueta;

    public FiltroPorEtiqueta(String etiqueta) {
        super(TipoFiltro.FILTRO_POR_ETIQUETA);
        this.etiqueta = etiqueta;
    }

    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getEtiquetas().contains(this.etiqueta);
    }
}
