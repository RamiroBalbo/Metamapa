package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Data
@Setter
public class ColeccionDTO {
    private UUID IdColeccion;
    private String TituloColeccion;
    private String DescripcionColeccion;
    private List<HechoDTO> Hechos;
}
