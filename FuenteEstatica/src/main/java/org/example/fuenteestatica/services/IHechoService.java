package org.example.fuenteestatica.services;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;

import java.util.List;

public interface IHechoService {
    List<HechoOutputDTO> findAll();

    // Carga hechos nuevos en el repository
    void reloadData();
}
