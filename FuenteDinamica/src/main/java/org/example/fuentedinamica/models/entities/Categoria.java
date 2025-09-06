package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "nombre")
    private String nombre;
}
