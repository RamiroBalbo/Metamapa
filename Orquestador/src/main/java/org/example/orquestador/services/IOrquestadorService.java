package org.example.orquestador.services;

import org.example.orquestador.models.dto.CambioDeEstadoDTO;
import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.SolicitudtDTO;
import org.example.orquestador.models.entities.FormatoArchivo;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface IOrquestadorService {
    List<ColeccionDTO> obtenerColeccionesDisponibles();
    List<ColeccionDTO> obtenerColeccionesFiltradas();
    List<HechoDTO> modoNavegacion(UUID coleccionId, TipoConsenso tipoConsenso);
    HechoDTO obtenerHecho(UUID hechoId);

    HechoDTO subirHecho(String contribuyente,HechoDTO hechoDTO);
    HechoDTO editarHecho(UUID hechoId,HechoDTO hechoDTO);

    ColeccionDTO subirColeccion(ColeccionDTO coleccionDTO);
    ColeccionDTO editarColeccion(UUID coleccionId, UUID personalId, ColeccionDTO coleccionDTO);

    SolicitudtDTO solicitarEliminacion(UUID idHecho, SolicitudtDTO solicitud);
    void eliminarColeccion(UUID coleccionId);
    void realizarCambioSobreEstado(CambioDeEstadoDTO cambio);

    void importarFuente(MultipartFile archivo, FormatoArchivo formato) throws IOException;
    ResponseEntity<Void> configurarAlgoritmo(UUID coleccionId, AlgoritmoDeConsenso algoritmo);
}

