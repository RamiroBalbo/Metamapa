package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

@Getter
public class FiltroPorTitulo extends Filtro {
    private String titulo;

    public FiltroPorTitulo(String titulo) {
        super(TipoFiltro.FILTRO_POR_TITULO);
        this.titulo = titulo;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getTitulo().equalsIgnoreCase(this.titulo);
    }
}
