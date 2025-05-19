package org.example.agregador.services;

import org.example.agregador.models.dtos.outputDTOs.coleccionOutputDTO;

import java.util.List;
import java.util.UUID;

public interface ColeccionService {
    coleccionOutputDTO findById(UUID id);
    List<coleccionOutputDTO> findAll();
}