package domain.filtros;

import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.util.List;

public class FiltroPorTitulo extends Filtro {
    private String titulo;

    public FiltroPorTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getTitulo().equalsIgnoreCase(this.titulo)
                )
                .toList();
    }

}
