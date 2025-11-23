package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;

@Data
@Getter
public class ColeccionInputDTO {
    private String TituloColeccion;
    private String DescripcionColeccion;
    private String algoritmoDeConsenso;
    private List<HechoOutputDTO> Hechos;

    // Criterios de pertenencia
    private List<FiltroRequestDTO> filtros;
}
