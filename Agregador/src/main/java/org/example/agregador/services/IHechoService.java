package org.example.agregador.services;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public interface IHechoService {
    HechoOutputDTO findById(UUID id);
    HechoOutputDTO update(UUID id, UUID personaId, HechoInputDTO dto);
    List<HechoOutputDTO> buscarPorTexto(String texto);

    List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId);

    List<HechoOutputDTO> findAll();

    void eliminarHecho(UUID id);

    HechoOutputDTO crearHecho(HechoInputDTO hecho);
}
