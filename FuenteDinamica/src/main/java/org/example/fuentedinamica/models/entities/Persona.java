package org.example.fuentedinamica.models.entities;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Getter
@Setter
public class Persona {
    private UUID id;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private Rol rol;
}
