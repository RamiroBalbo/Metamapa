package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.desastres.DesastresResponseDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IDesastresService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DesastresService implements IDesastresService {
    private WebClient webClient;

    public DesastresService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api-ddsi.disilab.ar/public").build();
    }

    private HechoOutputDTO transformar(DesastresDTO desastre){ //preguntar
        return new HechoOutputDTO(desastre.getTitulo(),
                desastre.getDescripcion(),
                desastre.getCategoria(),
                desastre.getLatitud(),desastre.getLongitud(),desastre.getFecha_hecho());
    }

    public Mono<List<HechoOutputDTO>> getDesastres(Integer pagina, Integer cantHechos){
        return webClient.get().
                uri(uriBuilder -> uriBuilder.path("/desastres").
                queryParam("pagina", pagina).
                queryParam("cantidad", cantHechos).build()).
                retrieve().
                bodyToMono(DesastresResponseDTO.class).
                map(DesastresResponseDTO::getData).
                map(lista->lista.stream().map(this::transformar).collect(Collectors.toList()));
    }

    private Mono<List<HechoOutputDTO>> getAllDesastresRec(Integer pagina,Integer cantHechos, List<HechoOutputDTO> acumulador){
        return getDesastres(pagina,cantHechos).flatMap(lista->{
            if(lista.isEmpty()){
                return Mono.just(acumulador);
            }else{
                acumulador.addAll(lista);
                return getAllDesastresRec(pagina+1,cantHechos,acumulador);
            }
        });
    }

    public Mono<List<HechoOutputDTO>> getAllDesastresPaginados(){ //preguntar
        Integer pagina=0;
        Integer cantHechos=100;
        List<HechoOutputDTO> hechos = new ArrayList<HechoOutputDTO>();

        return getAllDesastresRec(pagina,cantHechos,hechos);
    }

    public Mono<DesastresDTO> getDesastreById(Long id){ //Esto lo agregue por la especificacion de la api
        return webClient.
                get().
                uri("/desastres/{id}",id).
                retrieve().
                bodyToMono(DesastresDTO.class);
    }
}
