package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;

@Setter
@Getter
@Data
public class HechoDinamicaDTO {
    private String titulo;

    private String descripcion;

    private String categoria;

    private ZonedDateTime fechaDelAcontecimiento;

    private List<String> multimediaPaths;

    private UbicacionDinamicaDTO ubicacion;

    private UsuarioDTO contribuyente;

}