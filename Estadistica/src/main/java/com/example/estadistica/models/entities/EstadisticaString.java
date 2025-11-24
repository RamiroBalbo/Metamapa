package com.example.estadistica.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class EstadisticaString extends Estadistica {

    @Column(name = "String")
    private String valor;
}
