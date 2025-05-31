package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Hecho {
    //TODO: Moverlo a un config.properties
    private static final long DIAS_PARA_MODIFICAR = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    private String titulo;

    @NotBlank
    @Size(min = 30, max = 500)
    private String descripcion;

    @NotBlank
    private String categoria;

    @NotBlank
    private Double lat;

    @NotBlank
    private Double lon;

    @NotBlank
    private LocalDate fechaDelAcontecimiento;

    private LocalDate fechaDeCarga;

    private Boolean consultado;

    @ManyToOne
    private Persona contribuyente;

    @OneToOne
    private Multimedia multimedia;

    public Hecho() {
        this.consultado = false;
    }

    public Boolean modificacionPermitida() {
        LocalDate hoy = LocalDate.now();
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, hoy);

        return diasPasados <= DIAS_PARA_MODIFICAR;
    }
}