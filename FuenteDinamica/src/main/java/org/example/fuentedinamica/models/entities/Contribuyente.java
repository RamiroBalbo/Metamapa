package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Contribuyente {
    private UUID id;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    public Contribuyente() {
        this.nombre = "Anonimo";
    }

    public Contribuyente(String nombre, String ... args) {
        this.nombre = nombre;
        this.apellido = args[0];
        this.fechaNacimiento = LocalDate.ofEpochDay(Integer.parseInt(args[1]));
    }

    public Integer edad() {
        return Period.between(this.fechaNacimiento, LocalDate.now()).getYears();
    }
}