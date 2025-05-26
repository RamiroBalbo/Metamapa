package org.example.agregador.models.entities.filtro.filtroParaFechas;

import org.example.agregador.models.entities.Hecho;

import java.time.LocalDate;

public class FiltroEntreFechas extends FiltroPorFecha {
    private LocalDate fechaFin;

    public FiltroEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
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
