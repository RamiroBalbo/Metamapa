package org.example.agregador.models.entities.filtro.filtroParaFechas;

import org.example.agregador.models.entities.filtro.Filtro;

import java.time.LocalDate;

public abstract class FiltroPorFecha extends Filtro {
    protected LocalDate fecha;
}
