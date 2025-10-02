package com.example.estadistica.models.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.ZonedDateTime;
import java.util.UUID;


@Entity
@Table(name = "estadisticas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Estadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "Nombre")
    private String nombre;
    @Column(name = "Cantidad")
    private Long cantidad;
    @Column(name = "FechaGeneracion")
    private ZonedDateTime timestamp;
}


