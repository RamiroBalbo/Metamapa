package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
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
    private UbicacionOutputDTO ubicacionDTO;
    private UUID idContribuyente;
    private List<String> multimediaPaths;

}
