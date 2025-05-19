package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOCreacion;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOModificacion;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;

public interface IHechoService {

    HechoOutputDTO crear(HechoInputDTOCreacion hechoInputDTOCreacion) throws Exception;
    HechoOutputDTO actualizar(HechoInputDTOModificacion hechoInputDTO) throws Exception;

}
