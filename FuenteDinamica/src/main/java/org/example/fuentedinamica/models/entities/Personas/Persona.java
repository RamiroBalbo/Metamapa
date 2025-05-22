package org.example.fuentedinamica.models.entities.Personas;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Getter
@Setter
public abstract class Persona {
    protected UUID id;
    protected String nombre;
    protected String apellido;
    protected LocalDate fechaNacimiento;

    public Integer edad() {
        return Period.between(this.fechaNacimiento, LocalDate.now()).getYears();
    }
}
