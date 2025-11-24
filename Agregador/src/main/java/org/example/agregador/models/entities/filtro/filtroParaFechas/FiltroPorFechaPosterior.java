package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
public class FiltroPorFechaPosterior extends Filtro {
    private ZonedDateTime fecha;

    public FiltroPorFechaPosterior(ZonedDateTime fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDelAcontecimiento().isAfter(this.fecha);
    }
}
