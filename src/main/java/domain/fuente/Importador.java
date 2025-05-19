package domain.fuente;

import domain.datos.Hecho;

import java.util.List;

public class Importador {
    public List<Hecho> importarHechos(FuenteEstatica fuente) {
        List<Hecho> hechos = fuente.obtenerHechos();
        fuente.setFechaDeCargaDeTodosLos(hechos);
        fuente.setOrigenDeTodosLos(hechos);
        return hechos;
    }
}
