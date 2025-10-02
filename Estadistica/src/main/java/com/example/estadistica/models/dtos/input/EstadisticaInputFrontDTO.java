package com.example.estadistica.models.dtos.input;

import com.example.estadistica.models.entities.TipoDeCampo;
import lombok.Data;
import lombok.Getter;

import java.time.ZonedDateTime;

@Getter
@Data
public class EstadisticaInputFrontDTO {
    private Long id;
    private ZonedDateTime timestamp;
    private String titulo;
    private String descripcion;

    private Object valor;
    private TipoDeCampo tipo;
}
