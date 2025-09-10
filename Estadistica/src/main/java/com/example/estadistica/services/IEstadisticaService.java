package com.example.estadistica.services;

import com.example.estadistica.models.dtos.input.EstadisticaInputDTO;
import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IEstadisticaService {
    void actualizarEstadistica(EstadisticaInputDTO dto);
    void deleteEstadistica(UUID id);

    EstadNumOutputDTO findNumericaById(UUID id);
    EstadStringOutputDTO findStringById(UUID id);
    EstadFechaOutputDTO findFechaById(UUID id);

    List<EstadNumOutputDTO> findAllNumericas();
    List<EstadStringOutputDTO> findAllStrings();
    List<EstadFechaOutputDTO> findAllFechas();
}
