package org.example.fuentedinamica.models.entities.Personas;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Getter
@Setter
public class Contribuyente {
    protected UUID id;
    protected String nombre;
    protected String apellido;
    protected LocalDate fechaNacimiento;

    public Contribuyente() {
        this.nombre = "Anonimo";
    }

    public Contribuyente(String nombre, String ... args) {
        this.nombre = nombre;
        this.apellido = args[0];
        this.fechaNacimiento = LocalDate.ofEpochDay(Integer.parseInt(args[1]));
    }
}