package domain.filtros;

import domain.datos.Hecho;
import domain.datos.Ubicacion;
import domain.persona.Visualizador;

import java.util.List;

public class FiltroPorUbicacion extends Filtro {
    private Ubicacion ubicacion;

    public FiltroPorUbicacion(Visualizador visualizador, Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
        visualizador.agregarFiltro(this);
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream().filter(hecho -> hecho.getUbicacion().equals(ubicacion)).toList();
    }
}
