package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoResponseDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetaMapaService implements IMetaMapaService {
    private WebClient webClient;

    public MetaMapaService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8080/metamapa").build(); // poner el mockeo
    }

    private HechoOutputDTO transformarM(HechoDTO hechodto){ //preguntar
        return new HechoOutputDTO(hechodto.getTitulo(),hechodto.getDescripcion(),
                hechodto.getCategoria(),hechodto.getLat(),hechodto.getLon(),hechodto.getFecha() );
    }

    public Mono<List<HechoOutputDTO>> getHechosWithFilters(String categoria, LocalDate fecha_reporte_desde,
                                                           LocalDate fecha_reporte_hasta,
                                                           LocalDate fecha_acontecimiento_desde,
                                                           LocalDate fecha_acontecimiento_hasta){
        return webClient.get().uri(uriBuilder -> uriBuilder.path("/hechos").
                        queryParam("categoria",categoria).
                        queryParam("fecha_reporte_desde",fecha_reporte_desde).
                        queryParam("fecha_reporte_hasta",fecha_reporte_hasta).
                        queryParam("fecha_acontecimiento_desde",fecha_acontecimiento_desde).
                        queryParam("fecha_acontecimiento_hasta",fecha_acontecimiento_hasta).build()).
                retrieve().
                bodyToMono(HechoResponseDTO.class).
                map(HechoResponseDTO::getHechos).
                map(lista->lista.stream().map(this::transformarM).collect(Collectors.toList()));//rev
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

