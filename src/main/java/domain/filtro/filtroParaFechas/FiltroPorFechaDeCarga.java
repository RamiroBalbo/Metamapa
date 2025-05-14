package domain.filtro.filtroParaFechas;

import domain.datos.Hecho;
import domain.filtro.Filtro;

import java.time.LocalDate;

public class FiltroPorFechaDeCarga extends FiltroPorFecha {
    public FiltroPorFechaDeCarga(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDeCarga().equals(this.fecha);
    }
}
