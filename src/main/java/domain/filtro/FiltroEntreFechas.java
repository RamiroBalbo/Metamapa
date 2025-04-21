package domain.filtro;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroEntreFechas extends Filtro {
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public FiltroEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    @Override
    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos.stream()
                .filter(hecho ->
                        hecho.getFecha() != null &&
                                (hecho.getFecha().isEqual(fechaInicio) || hecho.getFecha().isAfter(fechaInicio)) &&
                                (hecho.getFecha().isEqual(fechaFin) || hecho.getFecha().isBefore(fechaFin))
                )
                .toList();
    }
}
