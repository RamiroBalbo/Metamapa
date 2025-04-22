package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorUbicacion extends Filtro {
    private float latitud;
    private float longitud;

    public FiltroPorUbicacion(float latitud, float longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        return Double.compare(hecho.getLat(), this.latitud) == 0 &&
                Double.compare(hecho.getLon(), this.longitud) == 0;
    }
}
