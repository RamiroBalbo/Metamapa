package domain.Fuente;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.datos.Origen;
import lombok.Getter;

import java.io.FileNotFoundException;
import java.util.List;

public abstract class Fuente {
    Origen origen;

    public void agregarHechosSegunCriterios(Coleccion coleccion) {
        List<Hecho> hechosInicial = this.importarHechos(); // Lista de hechos inicial

        List<Hecho> hechosSegunCriterio = coleccion
                .getCriteriosDePertenencia()
                .stream()
                .reduce(hechosInicial,
                        (hechos, filtro) -> filtro.aplicarFiltro(hechos),
                        (h1, h2) -> h1);

        this.setOrigenDeTodosLos(hechosSegunCriterio);

        coleccion.agregar(hechosSegunCriterio);
    }

    public abstract List<Hecho> importarHechos();

    public void setOrigenDeTodosLos(List<Hecho> hechos) {
        this.importarHechos().stream().forEach(h -> {
            h.setOrigen(origen);
        });
    }}
