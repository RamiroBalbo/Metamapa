package org.example.agregador.services;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;

import java.util.List;
import java.util.UUID;

public interface IColeccionService {
    ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO);
    ColeccionOutputDTO findById(UUID id);
    List<ColeccionOutputDTO> findAll();
    void actualizarHechosDeColecciones(List<Hecho> hechos);
    void addHechoToColeccionById(UUID hechoId, UUID coleccionId);
    void reload(UUID coleccionId);

    List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId);

    void addFiltroAndReload(UUID coleccionId, Filtro filtro);
    void deleteFiltroAndReload(UUID coleccionId, Filtro filtro);

    void patchTituloYDescripcion(UUID coleccionId, String titulo, String descripcion);
    void deleteColeccionById(UUID id);

    List<HechoOutputDTO> obtenerHechosConsensuados(UUID coleccionId);
    void modificarAlgoritmoDeConsenso(UUID coleccionId, AlgoritmoDeConsenso unAlgoritmo);
}