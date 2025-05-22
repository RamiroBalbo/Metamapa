package org.example.agregador.services;

import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IColeccionService {
    ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO);
    ColeccionOutputDTO findById(UUID id);
    List<ColeccionOutputDTO> findAll();
    void update(UUID id);
}