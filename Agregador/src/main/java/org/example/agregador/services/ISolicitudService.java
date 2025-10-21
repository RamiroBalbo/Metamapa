package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.models.entities.Estado;

import java.util.List;
import java.util.UUID;

public interface ISolicitudService {
    void cargarDenuncia (SolicitudInputDTO solicitud) throws Exception;
    SolicitudOutputDTO getSolicitud(UUID denunciaID);
    List<SolicitudOutputDTO> solicitudesEstado(Estado estado);

    List<SolicitudOutputDTO> getAllSolicitudes();

    void realizarCambioSobreSolicitud(UUID solicitudId, Estado dto);
}
