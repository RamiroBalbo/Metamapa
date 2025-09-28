package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;


@Setter
@Getter
@Data
public class HechoInputDTO {
    private String titulo;

    private String descripcion;

    private String categoria;

    private ZonedDateTime fechaDelAcontecimiento;

    private List<String> multimediaPaths;

    private UbicacionInputDTO inputUbicacion;

}
