package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.enums.Rol;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "apellido", nullable = false)
    private String apellido;

    @Column(name = "fechaNacimiento", nullable = false)
    private ZonedDateTime fechaNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;
}
