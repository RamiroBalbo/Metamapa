package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;

@Getter
public class FiltroPorCategoria extends Filtro {

    private String categoria;

    public FiltroPorCategoria(String categoria) {
        super(TipoFiltro.FILTRO_POR_CATEGORIA);
        this.categoria = categoria;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        if (hecho.getCategoria() == null) {
            return false;
        }
        String hechoCategoria = hecho.getCategoria().getNombre();
        return hechoCategoria != null && hechoCategoria.equalsIgnoreCase(categoria);
    }
}
