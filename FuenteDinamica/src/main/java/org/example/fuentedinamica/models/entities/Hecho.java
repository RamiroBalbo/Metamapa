package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.Personas.Contribuyente;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@Setter
public class Hecho {
    //TODO: Moverlo a un config.properties
    private static final long DIAS_PARA_MODIFICAR = 7;

    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Boolean consultado;
    private Contribuyente contribuyente;
    private Multimedia multimedia;

    public Hecho() {
        this.consultado = false;
    }

    public Boolean modificacionPermitida() throws Exception {
        LocalDate hoy = LocalDate.now();
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, hoy);

        return diasPasados <= DIAS_PARA_MODIFICAR;
    }
}