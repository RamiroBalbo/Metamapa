package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;

import java.time.LocalDate;

@Getter
public class FiltroPorFechaDeCarga extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaDeCarga(LocalDate fecha) {
        super(TipoFiltro.FILTRO_POR_FECHA_DE_CARGA);
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDeCarga().equals(this.fecha);
    }
}
