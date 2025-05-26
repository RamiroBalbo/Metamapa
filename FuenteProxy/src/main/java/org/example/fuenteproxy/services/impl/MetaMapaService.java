package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoResponseDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;


import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetaMapaService implements IMetaMapaService {
    private WebClient webClient;

    public MetaMapaService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8080/metamapa").build(); // poner el mockeo
    }

    private HechoOutputDTO transformarM(HechoDTO hechodto){ //preguntar
        HechoOutputDTO unHecho = new HechoOutputDTO();
        unHecho.setTitulo(hechodto.getTitulo());
        unHecho.setDescripcion(hechodto.getDescripcion());
        unHecho.setCategoria(hechodto.getCategoria());
        unHecho.setLat(hechodto.getLat());
        unHecho.setLon(hechodto.getLon());
        unHecho.setFecha(hechodto.getFecha());
        return unHecho;
    }

    public List<HechoOutputDTO> getHechosWhitFilters(Integer limit, Integer skip, String select){
        return webClient.get().uri(uriBuilder -> uriBuilder.path("/hechos").
                queryParam("limit",limit).
                queryParam("skip",skip).
                queryParam("select",select).build()).
                retrieve().
                bodyToMono(HechoResponseDTO.class).
                map(HechoResponseDTO::getHechos).
                map(lista->lista.stream().map(this::transformarM).collect(Collectors.toList())).block();//rev
    }

    public Flux<ColeccionDTO> getCollections(){
        return webClient.get().uri("/colecciones").retrieve().bodyToFlux(ColeccionDTO.class);
    } //ok

    public Flux<HechoDTO> getHechoInCollectionByID(Integer id){
        return webClient.get().uri("/colecciones/{identificador}/hechos",id).
                retrieve().
                bodyToFlux(HechoDTO.class);
    }

    //Solicitudes de eliminacion con post
    //y este
}
