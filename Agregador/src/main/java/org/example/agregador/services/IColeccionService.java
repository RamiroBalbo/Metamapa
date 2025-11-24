package org.example.agregador.services;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface IColeccionService {
    ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO);
    ColeccionOutputDTO findById(UUID id);
    Page<ColeccionOutputDTO> findAll(int page, int size, String titulo);
    void actualizarHechosDeColecciones(List<Hecho> hechos);
    void addHechoToColeccionById(UUID hechoId, UUID coleccionId);
    void reload(UUID coleccionId);

    void addFiltroAndReload(UUID coleccionId, Filtro filtro);
    void deleteFiltroAndReload(UUID coleccionId, Filtro filtro);

    void update(UUID coleccionId, ColeccionInputDTO dto);
    void deleteColeccionById(UUID id);

    ColeccionOutputDTO configurarAlgoritmoConsenso(UUID coleccionId, AlgoritmoDeConsenso algoritmo);

    List<ColeccionOutputDTO> getDestacadas();

    Page<HechoOutputDTO> navegacionUnificada(UUID coleccionId, String tipoConsenso, List<Filtro> filtros, int page, int size);

    boolean coleccionExistsByTitulo(String titulo4);
}