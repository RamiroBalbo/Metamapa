package org.example.orquestador.models.dto;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.orquestador.models.entities.Origen;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Setter
@Getter
public class HechoDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private List<String> etiquetas;
    private Double lat;
    private Double lon;
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    private Origen origen;
    private List<String> multimediaPaths; //se usa este

    private List<String> multimedia;
}