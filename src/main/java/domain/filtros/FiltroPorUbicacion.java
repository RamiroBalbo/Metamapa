package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.util.List;

public class FiltroPorUbicacion extends Filtro {
    private float latitud;
    private float longitud;

    public FiltroPorUbicacion(Visualizador visualizador, float latitud, float longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
        visualizador.agregarFiltro(this);
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream()
                .filter(hecho -> Float.compare(hecho.getLat(), latitud) == 0 &&
                        Float.compare(hecho.getLon(), longitud) == 0)
                .toList();
    }
}
