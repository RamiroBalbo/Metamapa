package com.example.estadistica.models.dtos.input;

import com.example.estadistica.models.entities.TipoDeCampo;
import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class EstadisticaInputDTO {
    private Object nombre;
    private Object cantidad;

    private TipoDeCampo tipo;
}
