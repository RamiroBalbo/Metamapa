package org.example.orquestador.models.dto;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionInputDTO {
    private String TituloColeccion;
    private String DescripcionColeccion;
    private String algoritmoDeConsenso;
    private List<HechoDTO> Hechos;

    // Criterios de pertenencia
    private List<FiltroRequestDTO> filtros;
}
