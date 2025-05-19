package domain.fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class FuenteEstatica {

    protected abstract List<Hecho> obtenerHechos();

    public void setFechaDeCargaDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setFechaDeCarga(LocalDate.now());
        });
    }

    public void setOrigenDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setOrigen(Origen.dataSet);
        });
    }
}
