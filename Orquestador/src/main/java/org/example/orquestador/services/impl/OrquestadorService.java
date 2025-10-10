package org.example.orquestador.services.impl;

import org.example.orquestador.models.dto.CambioDeEstadoDTO;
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

    private final WebClient webClientAgr;
    private final WebClient webClientDin;
    private final WebClient webClientEst;

    public OrquestadorService(WebClient.Builder webClientAgr, WebClient.Builder webClientDin, WebClient.Builder webClientEst) {
        this.webClientAgr = webClientAgr.baseUrl("poner url").build(); // TODO: poner el mockeo
        this.webClientDin = webClientDin.baseUrl("poner url").build();
        this.webClientEst = webClientEst.baseUrl("poner url").build();
    }

    // TODO: Ver los block, por los temas de asincronismo. Ademas ver lo que dijo rama de los dto con mayus
    //TODO: Ver si hacen falta inputs, outputs :c

    @Override
    public List<ColeccionDTO> obtenerColeccionesDisponibles() {
        return (List<ColeccionDTO>) webClientAgr.get().uri("/colecciones").retrieve().bodyToFlux(ColeccionDTO.class);//revisar
    }

    @Override
    public List<ColeccionDTO> obtenerColeccionesFiltradas() {
        return List.of(); // revisar
    }

    @Override
    public List<HechoDTO> modoNavegacion(UUID coleccionId, TipoConsenso tipoConsenso) {
        return (List<HechoDTO>) webClientAgr.get().uri(uriBuilder -> uriBuilder.path("/colecciones/{coleccionId}/navegacion").
                queryParam("navegacion", tipoConsenso).build(coleccionId)).retrieve().bodyToFlux(HechoDTO.class);
    }

    @Override
    public HechoDTO obtenerHecho(UUID hechoId) {
        return webClientAgr.get().uri(uriBuilder -> uriBuilder
                .path("/hechos/{hechoId}")
                .build(hechoId)).retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public HechoDTO subirHecho(UUID contribuyenteId,HechoDTO hechoDTO){
        return webClientDin.put().uri("/hechos/{contribuyenteId}").bodyValue(hechoDTO).retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public HechoDTO editarHecho(UUID hechoId, HechoDTO hechoDTO){
        return webClientAgr.post().uri(uriBuilder -> uriBuilder.
                path("/hechos/{id}")
                .build(hechoId)).bodyValue(hechoDTO).retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public ColeccionDTO subirColeccion(ColeccionDTO coleccion) {
        return webClientAgr.put().uri("/colecciones").bodyValue(coleccion).retrieve().bodyToMono(ColeccionDTO.class).block();
    }

    @Override
    public ColeccionDTO editarColeccion(UUID coleccionId, UUID personalId, ColeccionDTO coleccionDTO) {
        return webClientAgr.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{coleccionId}")
                        .queryParam("personalId", personalId)
                        .build(coleccionId))
                .bodyValue(coleccionDTO)
                .retrieve()
                .bodyToMono(ColeccionDTO.class)
                .block();
    }

    @Override
    public SolicitudtDTO solicitarEliminacion(UUID idHecho, SolicitudtDTO solicitud) {
        return webClientAgr.post()
                .uri("/solicitudes/nueva")
                .bodyValue(solicitud)
                .retrieve()
                .bodyToMono(SolicitudtDTO.class)
                .block();
        }

    @Override
    public void eliminarColeccion(UUID coleccionId) {
        webClientAgr.delete().uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{coleccionId}")
                        .build(coleccionId)).retrieve().bodyToMono(Void.class).block();
    }

    /* TODO: Resolver lo de los temas de algoritmos, porque es strategy del otro lado

    @Override
    public ColeccionDTO configurarAlgoritmoConsenso(UUID coleccionId, )
    */

    @Override
    public void realizarCambioSobreEstado(CambioDeEstadoDTO cambio){
        webClientAgr.post().uri("/estadoSolicitud").bodyValue(cambio).retrieve().bodyToMono(Void.class).block();
    }


}



