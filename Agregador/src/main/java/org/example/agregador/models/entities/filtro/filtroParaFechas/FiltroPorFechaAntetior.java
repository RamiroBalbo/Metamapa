package org.example.agregador.models.entities.filtro.filtroParaFechas;

import org.example.agregador.models.entities.Hecho;

import java.time.LocalDate;

public class FiltroPorFechaAntetior extends FiltroPorFecha {
    public FiltroPorFechaAntetior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
            return hecho.getFechaDelAcontecimiento().isBefore(this.fecha);
    }
}