package org.example.orquestador.services;

import org.example.orquestador.models.dto.*;
import org.example.orquestador.models.entities.Estado;
import org.example.orquestador.models.entities.AlgoritmosConsenso;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public interface IOrquestadorService {
    PageResponseDTO<ColeccionDTO> obtenerColeccionesDisponibles(String titulo, int page, int size);
    List<HechoDTO> modoNavegacion(UUID coleccionId, AlgoritmosConsenso algoritmosConsenso);
    HechoDTO obtenerHecho(UUID hechoId);
    PageResponseDTO<HechoMapaDTO> obtenerHechosMapa(int page, int size);

    UUID subirHecho(String contribuyente,HechoDTO hechoDTO);
    HechoDTO editarHecho(UUID hechoId,HechoDTO hechoDTO, String nombre);

    ColeccionDTO subirColeccion(ColeccionDTO coleccionDTO, String username);
    ColeccionDTO editarColeccion(UUID coleccionId, ColeccionDTO coleccionDTO, String nombre);

    void solicitarEliminacion(SolicitudDTO solicitud);
    void eliminarColeccion(UUID coleccionId, String username);
    void realizarCambioSobreEstado(UUID solicitudId,Estado estado, String username);

    void importarFuente(ArchivoDTO archivoDto, String username) throws IOException;
    ColeccionDTO configurarAlgoritmo(UUID coleccionId, AlgoritmoDeConsenso algoritmo, String username);

    List<ColeccionDTO> getColeccionesDestacadas();

    ColeccionDTO obtenerColeccion(UUID coleccionId);

    List<SolicitudDTO> obtenerSolicitudesPendientes(Estado estado);

    void realizarCambioSobreHecho(CambioDeHechoDTO dto, String username);

    void eliminarHecho(UUID hechoId, String user);

    PageResponseDTO<HechoDTO> obtenerHechosPaginados(int page, int size);

    List<CategoriaDTO> getAllCategorias();

    PageResponseDTO<HechoDTO> getMisHechos(String nombre, int page, int size);

    List<HechoDTO> obtenerHechosContribuyentes();

    CategoriaDTO obtenerCategoria(UUID categoriaId);

    UsuarioDTO findByIdUsuario(UUID id);

    List<String> subirArchivosMultimedia(List<MultipartFile> files);

    List<String> obtenerCiudades(String municipio);

    List<String> obtenerMunicipios(String provincia);

    List<String> obtenerProvincias();

    PageResponseDTO<HechoDTO> obtenerColeccionFiltrada(UUID coleccionId, ColeccionFiltradaRequest filtros);
}

