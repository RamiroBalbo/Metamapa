package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

public class FiltroPorOrigen extends Filtro {
    private Origen origen;

    public FiltroPorOrigen(Origen origen) {
        this.origen = origen;
    }

    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getOrigen() == this.origen;
    }
}
