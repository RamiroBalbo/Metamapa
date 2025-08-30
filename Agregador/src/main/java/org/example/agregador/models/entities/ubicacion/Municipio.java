package org.example.agregador.models.entities.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Entity
@Table(name = "Municipios")
@AllArgsConstructor
@NoArgsConstructor
public class Municipio {

    @Id
    private UUID id;

    @Column(name = "Nombre", nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "Provincia", nullable = false)
    private Provincia provincia;
}
