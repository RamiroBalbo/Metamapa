package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

@Getter
public class FiltroPorUbicacion extends Filtro {
    private double latitud;
    private double longitud;

    public FiltroPorUbicacion(double latitud, double longitud) {
        super(TipoFiltro.FILTRO_POR_UBICACION);
        this.latitud = latitud;
        this.longitud = longitud;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return Double.compare(hecho.getUbicacion().getLatitud(), this.latitud) == 0 &&
                Double.compare(hecho.getUbicacion().getLongitud(), this.longitud) == 0;
    }
}
