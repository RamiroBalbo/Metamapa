package com.example.estadistica.models.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;

@Setter
@Data
@AllArgsConstructor
public class EstadNumOutputDTO {
    private Long id;
    private ZonedDateTime timestamp;
    private String titulo;
    private String descripcion;

    private Integer valor;
}
