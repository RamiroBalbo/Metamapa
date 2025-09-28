package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Data
@Getter
public class HechoDinamicoInputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private UbicacionInputDTO ubicacionDTO;
    private UUID idContribuyente;
    private List<String> multimediaPaths;

}
