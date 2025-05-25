package org.example.agregador.services;

import domain.datos.Solicitud;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IHechoService {
    HechoOutputDTO findById(UUID id);
    List<HechoOutputDTO> findAll();
}
