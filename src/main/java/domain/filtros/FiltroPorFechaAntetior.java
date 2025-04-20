package domain.filtros;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaAntetior extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaAntetior(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getFecha().isBefore(this.fecha)
                )
                .toList();
    }
}