package org.example.agregador.models.entities.filtro;

import domain.datos.Hecho;

public class FiltroPorEtiqueta extends Filtro {
    private String etiqueta;

    public FiltroPorEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getEtiquetas().contains(etiqueta);
    }
}
