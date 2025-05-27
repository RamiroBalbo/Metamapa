package org.example.agregador.services;

import org.example.agregador.models.dtos.inputDTOs.SolicitudDTO;
import org.example.agregador.models.entities.Solicitud;

public interface ISolicitudService {
    void cargarDenuncia (SolicitudDTO solicitud) throws Exception;
    void cargarSolicitudSpam (SolicitudDTO solicitud) throws Exception;
}
