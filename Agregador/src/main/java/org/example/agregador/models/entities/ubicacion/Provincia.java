package org.example.agregador.models.entities.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table
public class Provincia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID codprovincia;

    @Column(name = "Nombre", nullable = false)
    private String nombre;

    public Provincia(String nombre) {
        this.nombre = nombre;
    }
}
