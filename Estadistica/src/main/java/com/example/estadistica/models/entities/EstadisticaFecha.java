package com.example.estadistica.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Setter
@Getter
@Entity
public class EstadisticaFecha extends Estadistica {

    @Column(name = "Fecha")
    private ZonedDateTime valor;
}
