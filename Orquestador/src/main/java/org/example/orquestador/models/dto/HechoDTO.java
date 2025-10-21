package org.example.orquestador.models.dto;
import lombok.Data;
import lombok.Setter;
import org.example.orquestador.models.entities.Origen;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Setter
public class HechoDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private List<String> etiquetas;
    private Long lat;
    private Long lon;
    private String Provincia;
    private String Municipio;
    private String Ciudad;
    private String Calle;
    private Integer Altura;
    private Origen origen;
    private String filePath;

    private List<String> multimedia;
}