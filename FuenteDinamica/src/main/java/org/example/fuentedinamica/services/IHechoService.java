package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOCreacion;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOModificacion;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;

public interface IHechoService {

    HechoOutputDTO crear(HechoInputDTOCreacion dto) throws Exception;
    HechoOutputDTO actualizar(HechoInputDTOModificacion dto) throws Exception;

}
