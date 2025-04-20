package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.filtros.Filtro;
import lombok.Setter;

import java.util.List;

import static domain.datos.Origen.contribuyente;

public class Visualizador {
    @Setter
    private List<Filtro> filtros;

    public void agregar(Filtro filtro) {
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
