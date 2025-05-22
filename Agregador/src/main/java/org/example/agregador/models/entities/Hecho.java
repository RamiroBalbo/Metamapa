package org.example.agregador.models.entities;

import lombok.Getter;
import lombok.Setter;
import org.example.agregador.models.entities.Contribuyente;
import org.example.agregador.models.entities.Origen;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Hecho {
    private static final long DIAS_PARA_MODIFICAR = 7;

    private UUID id;
    private Contribuyente contribuyente;
    private Origen origen;
    private List<String> etiquetas;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Boolean hechoDenunciado;

    public Boolean esValidoModificarlo() throws Exception {
        LocalDate hoy = LocalDate.now();
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, hoy);

        if (diasPasados > DIAS_PARA_MODIFICAR) {
            return false;
        }

        return true;
    }
}