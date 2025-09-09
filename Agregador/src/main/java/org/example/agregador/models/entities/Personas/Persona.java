package org.example.agregador.models.entities.Personas;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Personas")
public class Persona {

    //TODO:REVISAR CUANDO SE SETEA LA ID EN SERVICE
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "Nombre", nullable = false)
    private String nombre;

    @Column(name = "Apellido")
    private String apellido;

    @Column(name = "FechaNacimiento")
    private ZonedDateTime fechaNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "Rol")
    private Rol rol;

    public Persona(String nombre, String... args) {
        this.nombre = nombre;
        this.apellido = args.length > 0 ? args[0] : null;

        if (args.length > 1) {
            this.fechaNacimiento = ZonedDateTime.ofEpochDay(Long.parseLong(args[1]));
        }
    }
}