package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.entities.Hecho;

public class FiltroPorCategoria extends Filtro {
    private String categoria;

    public FiltroPorCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        String hechoCategoria = hecho.getCategoria();
        return hechoCategoria != null && hechoCategoria.equalsIgnoreCase(categoria);
    }
}
