package org.example.agregador.models.entities.filtro.filtroParaFechas;

import domain.datos.Hecho;

import java.time.LocalDate;

public class FiltroEntreFechas extends FiltroPorFecha {
    private LocalDate fechaFin;

    public FiltroEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        this.fecha = fechaInicio;
        this.fechaFin = fechaFin;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFecha() != null &&
                (hecho.getFecha().isEqual(this.fecha) || hecho.getFecha().isAfter(this.fecha)
                        &&
                (hecho.getFecha().isEqual(this.fechaFin) || hecho.getFecha().isBefore(this.fechaFin)));
    }
}
