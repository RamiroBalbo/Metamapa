package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IMetaMapaService {
    Mono<List<HechoOutputDTO>> getHechosWithFilters(Integer limit, Integer skip, String select);
    Flux<ColeccionDTO> getCollections();
    Flux<HechoDTO> getHechoInCollectionByID(Integer id);
}

