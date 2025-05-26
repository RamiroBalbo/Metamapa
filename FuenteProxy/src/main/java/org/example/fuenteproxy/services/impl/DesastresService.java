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
        HechoOutputDTO unHecho = new HechoOutputDTO();
        unHecho.setTitulo(desastre.getTitulo());
        unHecho.setDescripcion(desastre.getDescripcion());
        unHecho.setCategoria(desastre.getCategoria());
        unHecho.setLat(desastre.getLatitud());
        unHecho.setLon(desastre.getLongitud());
        unHecho.setFecha(desastre.getFecha_hecho());
        return unHecho;
    }

    public List<HechoOutputDTO> getDesastres(Integer pagina, Integer cantHechos){
        return webClient.get().
                uri(uriBuilder -> uriBuilder.path("/desastres").
                queryParam("pagina", pagina).
                queryParam("cantidad", cantHechos).build()).
                retrieve().
                bodyToMono(DesastresResponseDTO.class).
                map(DesastresResponseDTO::getData).
                map(lista->lista.stream().map(this::transformar).collect(Collectors.toList())).block();
    }

    public List<HechoOutputDTO> getAllDesastresPaginados(){ //preguntar
        Integer pagina=0;
        Integer cantHechos=100;
        List<HechoOutputDTO> hechos = new ArrayList<HechoOutputDTO>();
        
        while(true){
            List<HechoOutputDTO> desastresPagina = getDesastres(pagina,cantHechos);//OJO
            if(desastresPagina==null || desastresPagina.isEmpty()){
                break;
            }
            hechos.addAll(desastresPagina);
            pagina++;
        }
        return hechos;
    }

    public Mono<DesastresDTO> getDesastreById(Long id){ //Esto lo agregue por la especificacion de la api
        return webClient.
                get().
                uri("/desastres/{id}",id).
                retrieve().
                bodyToMono(DesastresDTO.class);
    }
}
