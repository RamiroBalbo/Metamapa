package org.example.agregador.models.entities.filtro.filtroParaFechas;

import domain.datos.Hecho;

import java.time.LocalDate;

public class FiltroPorFechaAntetior extends FiltroPorFecha {
    public FiltroPorFechaAntetior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
            return hecho.getFecha().isBefore(this.fecha);
    }
}