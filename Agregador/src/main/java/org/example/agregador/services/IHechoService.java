package org.example.agregador.services;

import org.example.agregador.models.dtos.CambioDeHechoDTO;
import org.example.agregador.models.dtos.PageResponseDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface IHechoService {
    HechoOutputDTO findById(UUID id);
    HechoOutputDTO update(UUID id, UUID personaId, HechoInputDTO dto);
    List<HechoOutputDTO> buscarPorTexto(String texto);

    List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId);

    List<HechoOutputDTO> findAll();

    Page<HechoOutputDTO> obtenerHechosPaginados(int page, int size);

    void eliminarHecho(UUID id);

    PageResponseDTO<HechoMapaDTO> getHechosMapaPaginados(int page, int size);

    void realizarCambioSobreHecho(CambioDeHechoDTO dto);

    Page<HechoOutputDTO> getMisHechos(UUID contribuyenteId,int page,int size);

    void marcarHechoComoDenunciado(UUID id);
}
