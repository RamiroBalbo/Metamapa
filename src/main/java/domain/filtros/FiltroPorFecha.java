package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFecha extends Filtro {
    private LocalDate fecha;

    public FiltroPorFecha(Visualizador visualizador, LocalDate fecha) {
        this.fecha = fecha;
        visualizador.agregarFiltro(this);
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream().filter(hecho -> hecho.getFecha().equals(fecha)).toList();
    }
}