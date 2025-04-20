package domain.Fuente;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.datos.Origen;
import lombok.Getter;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;

public abstract class Fuente implements Importador {
    protected Origen origen;

    // TODO: Repeticion de codigo con obtenerHechosFiltrados de Visualizador
    public void agregarHechosSegunCriterios(Coleccion coleccion) {
        List<Hecho> hechosInicial = this.importarHechos(); // Lista de hechos inicial

        List<Hecho> hechosSegunCriterio = coleccion
                .getCriteriosDePertenencia()
                .stream()
                .reduce(hechosInicial,
                        (hechos, filtro) -> filtro.aplicarFiltro(hechos),
                        (h1, h2) -> h1);

        this.setOrigenDeTodosLos(hechosSegunCriterio);

        this.setFechaDeCargaDeTodosLos(hechosSegunCriterio);

        coleccion.agregar(hechosSegunCriterio);
    }

    public abstract List<Hecho> importarHechos();

    private void setFechaDeCargaDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setFechaDeCarga(LocalDate.now());
        });
    }

    private void setOrigenDeTodosLos(List<Hecho> hechos) {
        hechos.forEach(h -> {
            h.setOrigen(this.origen);
        });
    }}
