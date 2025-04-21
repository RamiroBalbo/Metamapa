package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.filtro.Filtro;
import domain.filtro.FiltroPorDefecto;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Visualizador {
    @Setter
    private List<Filtro> filtros;

    public Visualizador() {
        this.filtros = new ArrayList<>();

        FiltroPorDefecto filtro = new FiltroPorDefecto();
        agregarFiltro(filtro);
    }

    public void agregarFiltro(Filtro filtro) {
        this.filtros.add(filtro);
    }

    public List<Hecho> obtenerHechosFiltrados(Coleccion coleccion) {
        List<Hecho> hechosInicial = coleccion.getHechos(); // Lista de hechos inicial

        return this.filtros
                .stream()
                .reduce(hechosInicial,
                        (hechos, filtro) -> filtro.aplicarFiltro(hechos),
                        (h1, h2) -> h1);
    }
}
