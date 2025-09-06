package org.example.fuentedinamica.models.entities.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table
public class Provincia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "UUID")
    private UUID codprovincia;

    @Column(name = "Nombre", nullable = false)
    private String nombre;
}
