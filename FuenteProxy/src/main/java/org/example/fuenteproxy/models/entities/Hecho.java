package org.example.fuenteproxy.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="Hechos")
public class Hecho {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private UUID id;

    @Column(name="titulo", nullable = false, unique = true)
    private String titulo;

    @Column(name="Descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name="Categoria", nullable = false)
    private String categoria;

    @Column(name="Latitud", nullable = false)
    private Double lat;

    @Column(name="Longitud", nullable = false)
    private Double lon;

    @Column(name="FechaAcontecimiento", nullable = false)
    private ZonedDateTime fechaAcontecimiento;

    @Column(name="FechaCarga", nullable = false)
    private ZonedDateTime fechaCarga;

    @Column(name = "hechoConsultado", nullable = false)
    private Boolean consultado;


}
