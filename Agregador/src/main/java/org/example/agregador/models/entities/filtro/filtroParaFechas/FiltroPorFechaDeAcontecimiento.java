package org.example.agregador.models.entities.filtro.filtroParaFechas;

import org.example.agregador.models.entities.Hecho;

import java.time.LocalDate;

public class FiltroPorFechaDeAcontecimiento extends FiltroPorFecha {
    public FiltroPorFechaDeAcontecimiento(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDelAcontecimiento().equals(this.fecha);
    }
}