package org.example.orquestador.services.impl;

import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.SolicitudtDTO;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.services.IOrquestadorService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

@Service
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
                queryParam("navegacion", tipoConsenso).build(coleccionId)).retrieve().bodyToFlux(HechoDTO.class);
    }

    @Override
    public HechoDTO subirHecho(HechoDTO hecho) {
        return webClient.post().uri("/hechos/nuevoHecho").bodyValue(hecho).retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public HechoDTO editarHecho(UUID hechoId, UUID personalId, HechoDTO hechoDTO) {
        return webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/hechos/{id}")
                        .queryParam("personalId", personalId)
                        .build(hechoId))
                .bodyValue(hechoDTO)
                .retrieve()
                .bodyToMono(HechoDTO.class)
                .block();
    }

    @Override
    public SolicitudtDTO solicitarEliminacion(UUID idHecho, SolicitudtDTO solicitud) {
        return webClient.post()
                .uri("/solicitudes/nueva")
                .bodyValue(solicitud)
                .retrieve()
                .bodyToMono(SolicitudtDTO.class)
                .block();
        }

    @Override
    public void eliminarHecho(UUID idHecho) {
        webClient.delete().uri(uriBuilder -> uriBuilder
                        .path("/solicitudes/eliminar/{idHecho}")
                        .build(idHecho)).retrieve().bodyToMono(Void.class).block();
    }
}



