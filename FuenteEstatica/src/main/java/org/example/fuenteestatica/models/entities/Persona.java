package org.example.fuenteestatica.models.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.enums.Rol;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private Rol rol;
}
