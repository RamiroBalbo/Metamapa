package org.example.agregador.models.entities.filtro.filtroParaFechas;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;

import java.time.LocalDate;

@Getter
public class FiltroPorFechaPosterior extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaPosterior(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getFechaDelAcontecimiento().isAfter(this.fecha);
    }
}
