package org.example.agregador.models.entities.filtro.filtroParaFechas;

import domain.datos.Hecho;

import java.time.LocalDate;

public class FiltroPorFechaPosterior extends FiltroPorFecha {

    public FiltroPorFechaPosterior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFecha().isAfter(this.fecha);
    }
}
