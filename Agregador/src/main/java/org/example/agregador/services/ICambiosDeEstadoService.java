package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;

import java.util.UUID;

public interface ICambiosDeEstadoService {
    void realizarCambio(UUID solicitudId, CambioDeEstadoInputDTO cambioDTO);

    CambioDeEstadoOutputDTO revisarCambio(UUID solicitudId);

}
