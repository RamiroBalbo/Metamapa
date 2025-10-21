package org.example.agregador.models.entities.Personas;

import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "Personas")
public class Persona {

    //TODO:REVISAR CUANDO SE SETEA LA ID EN SERVICE
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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

}