package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;

import java.io.IOException;
import java.util.UUID;

public interface ICambiosDeEstadoService {
    void realizarCambio( CambioDeEstadoInputDTO cambioDTO) throws IOException;

    CambioDeEstadoOutputDTO revisarCambio(UUID solicitudId);

}
