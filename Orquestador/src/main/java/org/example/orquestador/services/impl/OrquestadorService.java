package org.example.orquestador.services.impl;

import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.services.IOrquestadorService;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

public class OrquestadorService implements IOrquestadorService {

    private final WebClient webClient;

    public OrquestadorService(WebClient.Builder webClient) {
        this.webClient = webClient.baseUrl("poner url").build(); // poner el mockeo
    }

    @Override
    public List<ColeccionDTO> obtenerColeccionesDisponibles() {
        return (List<ColeccionDTO>) webClient.get().uri("/colecciones").retrieve().bodyToFlux(ColeccionDTO.class);//revisar
    }

    @Override
    public List<ColeccionDTO> obtenerColeccionesFiltradas() {
        return List.of(); // revisar
    }

    @Override
    public List<HechoDTO> modoNavegacion(UUID coleccionId, TipoConsenso tipoConsenso) {
        return (List<HechoDTO>) webClient.get().uri(uriBuilder -> uriBuilder.path("/colecciones/{coleccionId}/navegacion").
                queryParam("coleccionId",coleccionId).
                queryParam("navegacion", tipoConsenso).build()).retrieve().bodyToFlux(HechoDTO.class);
    }

    @Override
    public HechoDTO subirHecho() {
        return webClient.post().uri("/hechos/nuevoHecho").retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public HechoDTO editarHecho(UUID hechoId, UUID personalId, HechoDTO hechoDTO) {
        return webClient.post().uri("/hechos/{id}").retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public void solicitarEliminacion(UUID idHecho) {
        webClient.post().uri("/solicitudes/nueva").retrieve().bodyToMono(HechoDTO.class).block(); //TODO: Poner el dto
    }

    @Override
    public void eliminarHecho(UUID idHecho) {
        webClient.delete().uri("/solicitudes/eliminar/{idHecho}").retrieve().bodyToMono(HechoDTO.class).block(); // TODO: agregar el dto que va
    }
}
