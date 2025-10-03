package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

import java.time.ZonedDateTime;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_FECHAS_DE_CARGA")
public class FiltroPorFechaDeCarga extends Filtro {

    @Column(name = "fecha_de_carga_inicio")
    private ZonedDateTime fechaInicio; // opcional
    @Column(name = "fecha_de_carga_fin")
    private ZonedDateTime fechaFin;    // opcional

    public FiltroPorFechaDeCarga(ZonedDateTime fechaInicio, ZonedDateTime fechaFin) {
        super(TipoFiltro.FILTRO_POR_FECHAS_DE_CARGA);
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public FiltroPorFechaDeCarga() {

    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        ZonedDateTime fechaCarga = hecho.getFechaDeCarga();
        if (fechaCarga == null) return false;

        // Solo fechaInicio
        if (fechaInicio != null && fechaFin == null) {
            return !fechaCarga.isBefore(fechaInicio); // >= fechaInicio
        }

        // Solo fechaFin
        if (fechaInicio == null && fechaFin != null) {
            return !fechaCarga.isAfter(fechaFin); // <= fechaFin
        }

        // Ambas fechas
        if (fechaInicio != null && fechaFin != null) {
            return (!fechaCarga.isBefore(fechaInicio)) && (!fechaCarga.isAfter(fechaFin));
        }

        // Ninguna fecha: no filtra
        return true;
    }
}
