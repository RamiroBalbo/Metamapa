package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IHechoService {

    HechoOutputDTO create(HechoInputDTO dto) throws Exception;
    List<HechoOutputDTO> findAll() throws Exception;
    List<HechoOutputDTO> findAllNew() throws Exception;
    HechoOutputDTO update(UUID id, HechoInputDTO dto) throws Exception;

}
