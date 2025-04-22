package domain.filtro;

import domain.datos.Hecho;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaDeCarga extends Filtro{
    private LocalDate fecha;

    public FiltroPorFechaDeCarga(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        return hecho.getFechaDeCarga().equals(this.fecha);
    }
}
