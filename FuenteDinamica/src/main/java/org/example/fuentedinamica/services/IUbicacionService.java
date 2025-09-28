package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;

public interface IUbicacionService {
    Ubicacion create(UbicacionInputDTO dto);
}
