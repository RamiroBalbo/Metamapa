package org.example.agregador.models.entities.Personas;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Contribuyente {

    @Id
    private UUID id;

    private String nombre;

    private String apellido;

    private LocalDate fechaNacimiento;

    public Contribuyente(String nombre, String... args) {
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.apellido = args.length > 0 ? args[0] : null;

        if (args.length > 1) {
            this.fechaNacimiento = LocalDate.ofEpochDay(Long.parseLong(args[1]));
        }
    }
}