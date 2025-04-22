package domain.filtro;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaPosterior extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaPosterior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        return hecho.getFecha().isAfter(this.fecha);
    }
}
