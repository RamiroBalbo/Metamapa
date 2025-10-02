package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoResponseDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import org.example.fuenteproxy.models.repositories.IHechoRepository;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;



import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;

@Import(ModelMapperConfig.class)
@Service
public class MetaMapaService implements IMetaMapaService {
    private WebClient webClient;
    private IHechoRepository hechoRepository;

    @Autowired
    private ModelMapper modelMapper;

    public MetaMapaService(WebClient.Builder webClientBuilder,IHechoRepository hechoRepositorio) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8082/metamapa").build(); // poner el mockeo
        this.hechoRepository=hechoRepositorio;
    }


    public List<Hecho> getHechosWithFilters(String categoria, ZonedDateTime fecha_reporte_desde,
                                                           ZonedDateTime fecha_reporte_hasta,
                                                           ZonedDateTime fecha_acontecimiento_desde,
                                                           ZonedDateTime fecha_acontecimiento_hasta){
        return webClient.get().uri(uriBuilder -> uriBuilder.path("/hechos").
                        queryParam("categoria",categoria).
                        queryParam("fecha_reporte_desde",fecha_reporte_desde).
                        queryParam("fecha_reporte_hasta",fecha_reporte_hasta).
                        queryParam("fecha_acontecimiento_desde",fecha_acontecimiento_desde).
                        queryParam("fecha_acontecimiento_hasta",fecha_acontecimiento_hasta).build()).
                retrieve().
                bodyToMono(HechoResponseDTO.class).
                map(HechoResponseDTO::getHechos).
                map(lista->lista.stream().map(hecho->modelMapper.map(hecho, Hecho.class))
                        .toList()).block();//rev
    }



    public Flux<ColeccionDTO> getCollections(){
        return webClient.get().uri("/colecciones").retrieve().bodyToFlux(ColeccionDTO.class);
    } //ok

    public Flux<HechoInputDTO> getHechoInCollectionByID(Integer id){
        return webClient.get().uri("/colecciones/{identificador}/hechos",id).
                retrieve().
                bodyToFlux(HechoInputDTO.class);
    }

    //Solicitudes de eliminacion con post
    //y este
}

