package domain.filtro;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaAntetior extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaAntetior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
            return hecho.getFecha().isBefore(this.fecha);
    }
}