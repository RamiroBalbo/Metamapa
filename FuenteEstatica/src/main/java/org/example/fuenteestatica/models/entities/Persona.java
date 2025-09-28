package org.example.fuenteestatica.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.enums.Rol;

import java.time.ZonedDateTime; import java.time.ZoneId; import java.time.ZoneId;
import java.util.UUID;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name="Personas")
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name="Nombre")
    private String nombre;

    @Column(name="Apellido")
    private String apellido;

    @Column(name="Fecha_nacimiento")
    private ZonedDateTime fechaNacimiento;

    private Rol rol;
}
