package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;
import org.example.agregador.models.entities.Origen;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Data
@Setter
public class HechoOutputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private Double lat;
    private Double lon;
    private Origen origen;
    private String filePath;

}
