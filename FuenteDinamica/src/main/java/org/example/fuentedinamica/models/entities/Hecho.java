package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Getter
@Setter
public class Hecho {
    private static final long DIAS_PARA_MODIFICAR = 7;

    private Long id;
    private Contribuyente contribuyente;
    private Origen origen;
    private List<String> etiquetas;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Long lat;
    private Long lon;
    private LocalDate fechaDelAcontecimiento;
    private LocalDate fechaDeCarga;
    private Boolean hechoDenunciado;

    public Boolean esValidoModificarlo() throws Exception {
        LocalDate hoy = LocalDate.now();
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, hoy);

        if (diasPasados > DIAS_PARA_MODIFICAR) {
            throw new Exception("Ya se paso el tiempo de validez para modificar");
        }

        return true;
    }
}