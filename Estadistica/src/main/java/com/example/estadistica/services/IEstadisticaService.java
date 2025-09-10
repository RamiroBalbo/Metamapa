package com.example.estadistica.services;

import com.example.estadistica.models.dtos.input.EstadisticaInputDTO;
import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;

import java.util.List;
import java.util.UUID;

public interface IEstadisticaService {
    void actualizarEstadistica(EstadisticaInputDTO dto);
    void deleteEstadistica(Long id, String tipo);

    EstadNumOutputDTO findNumericaById(Long id);
    EstadStringOutputDTO findStringById(Long id);
    EstadFechaOutputDTO findFechaById(Long id);

    List<EstadNumOutputDTO> findAllNumericas();
    List<EstadStringOutputDTO> findAllStrings();
    List<EstadFechaOutputDTO> findAllFechas();
}
