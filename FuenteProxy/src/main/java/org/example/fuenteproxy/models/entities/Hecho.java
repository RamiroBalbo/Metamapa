package org.example.fuenteproxy.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name="Hechos")
public class Hecho {
    @Id
    private UUID id;

    @Column(name="titulo", nullable = false)
    private String titulo;

    @Column(name="Descripcion", nullable = false)
    private String descripcion;

    @Column(name="Cateoria", nullable = false)
    private String categoria;

    @Column(name="Latitud", nullable = false)
    private Double lat;

    @Column(name="Longitud", nullable = false)
    private Double lon;

    @Column(name="Fecha", nullable = false)
    private LocalDate fecha;

}
