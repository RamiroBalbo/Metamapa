package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.entities.Hecho;

public class FiltroPorTitulo extends Filtro {
    private String titulo;

    public FiltroPorTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getTitulo().equalsIgnoreCase(this.titulo);
    }
}
