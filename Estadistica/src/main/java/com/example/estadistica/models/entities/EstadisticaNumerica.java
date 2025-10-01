package com.example.estadistica.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class EstadisticaNumerica extends Estadistica{


    @Column(name = "Valor")
    private Integer valor;
}
