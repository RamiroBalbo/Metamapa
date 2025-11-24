package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

import java.time.ZonedDateTime;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_FECHAS_DE_ACONTECIMIENTO")
public class FiltroPorFechaDeAcontecimiento extends Filtro {

    @Column(name = "fecha_de_acontecimiento_inicio")
    private ZonedDateTime fechaInicio; // opcional
    @Column(name = "fecha_de_acontecimiento_fin")
    private ZonedDateTime fechaFin;    // opcional

    public FiltroPorFechaDeAcontecimiento(ZonedDateTime fechaInicio, ZonedDateTime fechaFin) {
        super(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO);
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public FiltroPorFechaDeAcontecimiento() {

    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        ZonedDateTime fechaHecho = hecho.getFechaDelAcontecimiento();
        if (fechaHecho == null) return false;

        // Si solo hay fechaInicio
        if (fechaInicio != null && fechaFin == null) {
            return !fechaHecho.isBefore(fechaInicio); // >= fechaInicio
        }

        // Si solo hay fechaFin
        if (fechaInicio == null && fechaFin != null) {
            return !fechaHecho.isAfter(fechaFin); // <= fechaFin
        }

        // Si hay ambas fechas
        if (fechaInicio != null && fechaFin != null) {
            return ( !fechaHecho.isBefore(fechaInicio) ) && ( !fechaHecho.isAfter(fechaFin) );
        }

        // Si no hay ninguna fecha definida, devuelve true (no filtra)
        return true;
    }
}