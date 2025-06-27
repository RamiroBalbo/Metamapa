package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IHechoService {

    HechoOutputDTO create(UUID contribuyenteId, HechoInputDTO dto) throws Exception;
    List<HechoOutputDTO> findAll() throws Exception;
    HechoOutputDTO update(UUID id, UUID contribuyenteId, HechoInputDTO dto) throws Exception;

}
