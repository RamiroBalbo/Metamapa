package domain.filtro.filtroParaFechas;

import domain.datos.Hecho;
import domain.filtro.Filtro;

import java.time.LocalDate;

public class FiltroPorFechaDeAcontecimiento extends FiltroPorFecha {
    public FiltroPorFechaDeAcontecimiento(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFecha().equals(this.fecha);
    }
}