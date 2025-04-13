package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;

import java.util.List;
import java.util.function.Function;

public class Visualizador {
    public List<Hecho> navegarColeccion(Coleccion coleccion) {
        return coleccion.getHechos();
    }

}
