package org.example.orquestador.services;

import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.SolicitudtDTO;
import org.example.orquestador.models.entities.TipoConsenso;

import java.util.List;
import java.util.UUID;

public interface IOrquestadorService {
    List<ColeccionDTO> obtenerColeccionesDisponibles();
    List<ColeccionDTO> obtenerColeccionesFiltradas();
    List<HechoDTO> modoNavegacion(UUID coleccionId, TipoConsenso tipoConsenso);
    HechoDTO subirHecho(HechoDTO hechoDTO);

    HechoDTO editarHecho(UUID hechoId, UUID personalId, HechoDTO hechoDTO);

    SolicitudtDTO solicitarEliminacion(UUID idHecho, SolicitudtDTO solicitud);
    void eliminarHecho(UUID idHecho);
}
