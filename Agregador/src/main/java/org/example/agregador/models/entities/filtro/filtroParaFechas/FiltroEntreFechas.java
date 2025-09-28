package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
public class FiltroEntreFechas extends Filtro {
    private ZonedDateTime fecha;
    private ZonedDateTime fechaFin;

    public FiltroEntreFechas(ZonedDateTime fechaInicio, ZonedDateTime fechaFin) {
        super(TipoFiltro.FILTRO_ENTRE_FECHAS);
        this.fecha = fechaInicio;
        this.fechaFin = fechaFin;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDelAcontecimiento() != null &&
                (hecho.getFechaDelAcontecimiento().isEqual(this.fecha) || hecho.getFechaDelAcontecimiento().isAfter(this.fecha)
                        &&
                (hecho.getFechaDelAcontecimiento().isEqual(this.fechaFin) || hecho.getFechaDelAcontecimiento().isBefore(this.fechaFin)));
    }
}
