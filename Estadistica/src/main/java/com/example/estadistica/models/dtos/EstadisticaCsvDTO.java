package com.example.estadistica.models.dtos;

import com.opencsv.bean.CsvBindByName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaCsvDTO {
    @CsvBindByName(column = "Nombre")
    private String nombre;

    @CsvBindByName(column = "Cantidad")
    private Long cantidad;

    @CsvBindByName(column = "Fecha Generacion")
    private LocalDateTime timestamp;

}