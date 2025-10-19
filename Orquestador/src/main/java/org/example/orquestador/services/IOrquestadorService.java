package org.example.orquestador.services;

import org.example.orquestador.models.dto.*;
import org.example.orquestador.models.entities.Estado;
import org.example.orquestador.models.entities.FormatoArchivo;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public interface IOrquestadorService {
    PageResponseDTO<ColeccionDTO> obtenerColeccionesDisponibles(int page, int size);
    List<HechoDTO> modoNavegacion(UUID coleccionId, TipoConsenso tipoConsenso);
    HechoDTO obtenerHecho(UUID hechoId);
    PageResponseDTO<HechoMapaDTO> obtenerHechosMapa(int page, int size);

    HechoDTO subirHecho(String contribuyente,HechoDTO hechoDTO);
    HechoDTO editarHecho(UUID hechoId,HechoDTO hechoDTO);

    ColeccionDTO subirColeccion(ColeccionDTO coleccionDTO);
    ColeccionDTO editarColeccion(UUID coleccionId, UUID personalId, ColeccionDTO coleccionDTO);

    SolicitudtDTO solicitarEliminacion(UUID idHecho, SolicitudtDTO solicitud);
    void eliminarColeccion(UUID coleccionId);
    void realizarCambioSobreEstado(CambioDeEstadoDTO cambio);

    void importarFuente(ArchivoDTO archivoDto) throws IOException;
    ColeccionDTO configurarAlgoritmo(UUID coleccionId, AlgoritmoDeConsenso algoritmo);

    List<ColeccionDTO> getColeccionesDestacadas();

    ColeccionDTO obtenerColeccion(UUID coleccionId);

    PageResponseDTO<HechoDTO> obtenerColeccionFiltrada(UUID coleccionId, String tipoDeNavegacion, String origen,
                                                       String categoria, String etiqueta, ZonedDateTime fechaInicio, ZonedDateTime fechaFin,int page,
                                                       int size);
    List<SolicitudtDTO> obtenerSolicitudesPendientes(Estado estado);

    void realizarCambioSobreHecho(CambioDeHechoDTO dto);

    void eliminarHecho(UUID hechoId);

    PageResponseDTO<HechoDTO> obtenerHechosPaginados(int page, int size);

    List<CategoriaDTO> getAllCategorias();

    List<HechoDTO> getMisHechos(String nombre);

    List<HechoDTO> obtenerHechosContribuyentes();

    CategoriaDTO obtenerCategoria(UUID categoriaId);
}

