package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
public class FiltroPorFechaDeAcontecimiento extends Filtro {
    private ZonedDateTime fecha;

    public FiltroPorFechaDeAcontecimiento(ZonedDateTime fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDelAcontecimiento().equals(this.fecha);
    }
}