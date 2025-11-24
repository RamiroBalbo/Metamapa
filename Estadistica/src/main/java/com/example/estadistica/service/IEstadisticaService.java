package com.example.estadistica.service;

import com.example.estadistica.models.dtos.input.EstadisticaInputDTO;
import com.example.estadistica.models.dtos.input.EstadisticaInputFrontDTO;
import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;

import java.util.List;

public interface IEstadisticaService {
    void actualizarEstadistica(EstadisticaInputFrontDTO dto);
    void deleteEstadistica(Long id, String tipo);
    void guardarEstadisticas(List<EstadisticaInputDTO> estadisticas);
    void exportarEstadisticasMensuales();

    EstadNumOutputDTO findNumericaById(Long id);
    EstadStringOutputDTO findStringById(Long id);
    EstadFechaOutputDTO findFechaById(Long id);

    List<EstadNumOutputDTO> findAllNumericas();
    List<EstadStringOutputDTO> findAllStrings();
    List<EstadFechaOutputDTO> findAllFechas();


}