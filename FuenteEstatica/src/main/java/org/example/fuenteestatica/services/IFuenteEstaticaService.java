package org.example.fuenteestatica.services;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;

public interface IFuenteEstaticaService {
    public List<HechoOutputDTO> findAll();
}
