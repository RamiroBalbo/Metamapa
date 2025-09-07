package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.UbicacionOutputDTO;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;

import java.util.Optional;
import java.util.UUID;

public interface IUbicacionService {
    void crearUbicacionFija(UbicacionInputDTO dto);

    UbicacionOutputDTO create(UbicacionInputDTO dto);

    UbicacionOutputDTO update(UUID id, UbicacionInputDTO dto);
}
