package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
public class FiltroPorFechaDeCarga extends Filtro {
    private ZonedDateTime fecha;

    public FiltroPorFechaDeCarga(ZonedDateTime fecha) {
        super(TipoFiltro.FILTRO_POR_FECHA_DE_CARGA);
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDeCarga().equals(this.fecha);
    }
}
