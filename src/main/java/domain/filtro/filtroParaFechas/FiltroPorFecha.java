package domain.filtro.filtroParaFechas;

import domain.filtro.FiltrosUtils.Filtro;

import java.time.LocalDate;

public abstract class FiltroPorFecha extends Filtro {
    protected LocalDate fecha;
}
