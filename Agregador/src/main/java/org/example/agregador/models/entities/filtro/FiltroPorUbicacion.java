package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.entities.Hecho;

public class FiltroPorUbicacion extends Filtro {
    private Double latitud;
    private Double longitud;

    public FiltroPorUbicacion(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return Double.compare(hecho.getLat(), this.latitud) == 0 &&
                Double.compare(hecho.getLon(), this.longitud) == 0;
    }
}
