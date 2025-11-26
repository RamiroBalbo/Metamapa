package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;

@Setter
@Getter
@Data
//TODO: Esto luego se valida en la request
public class HechoInputDTO {
    private String titulo;

    private String descripcion;

    private CategoriaInputDTO categoria;

    private ZonedDateTime fechaDelAcontecimiento;

    private UbicacionInputDTO inputUbicacion;

    private List<String> multimediaPaths;

}
