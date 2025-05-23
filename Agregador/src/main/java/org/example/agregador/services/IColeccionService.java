package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

public interface IColeccionService {
    ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO);
    ColeccionOutputDTO findById(UUID id);
    List<ColeccionOutputDTO> findAll();
    void update(Coleccion coleccion, List<Hecho> hechos);
    void updateAll(List<Hecho> hechos);
}