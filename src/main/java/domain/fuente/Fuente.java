package domain.fuente;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.time.LocalDate;
import java.util.List;

public abstract class Fuente implements Importador {
    protected Origen origen;

    public abstract List<Hecho> importarHechos();

    public void setFechaDeCargaDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setFechaDeCarga(LocalDate.now());
        });
    }

    public void setOrigenDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setOrigen(this.origen);
        });
    }}
