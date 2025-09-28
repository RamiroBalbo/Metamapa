package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.UbicacionOutputDTO;

public interface IUbicacionService {
    UbicacionOutputDTO create(UbicacionInputDTO dto);
}
