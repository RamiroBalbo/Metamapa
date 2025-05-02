package domain.fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Fuente implements Importador {
    protected Origen origen;

    public List<Hecho> importarHechos() {
        List<Hecho> hechos = obtenerHechos();
        setFechaDeCargaDeTodosLos(hechos);
        setOrigenDeTodosLos(hechos);
        return hechos;
    };

    protected abstract List<Hecho> obtenerHechos();

    private void setFechaDeCargaDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setFechaDeCarga(LocalDate.now());
        });
    }

    private void setOrigenDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setOrigen(this.origen);
        });
    }
}
