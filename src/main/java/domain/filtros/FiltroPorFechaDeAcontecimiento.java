package domain.filtros;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaDeAcontecimiento extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaDeAcontecimiento(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getFecha().equals(this.fecha)
                )
                .toList();
    }
}