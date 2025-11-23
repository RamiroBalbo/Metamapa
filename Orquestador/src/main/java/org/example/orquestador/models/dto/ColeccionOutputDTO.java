package org.example.orquestador.models.dto;

import lombok.Data;
import org.example.orquestador.models.entities.AlgoritmosConsenso;

import java.util.List;

@Data
public class ColeccionOutputDTO {
    private String tituloColeccion;
    private String descripcionColeccion;
    private AlgoritmosConsenso algoritmoDeConsenso;

    // NUEVO: lista de filtros
    private List<FiltroRequestDTO> filtrosDePertenencia;

    
}
