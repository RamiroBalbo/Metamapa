package org.example.fuenteproxy.controller;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

// Esta es mi api rest, consume a los services de las apis
@RestController
public class FuenteProxyController {
    private final IDesastresService apiDesastresService;
    private final IMetaMapaService apiMetaMapaService;

    public FuenteProxyController(IDesastresService apiDesastresService, IMetaMapaService apiMetaMapaService) {
        this.apiDesastresService = apiDesastresService;
        this.apiMetaMapaService = apiMetaMapaService;
        // agregar metamapa
    }

    @GetMapping("/hechos")
    public List<HechoOutputDTO> obtenerTodosLosDesastres(){
        List<HechoOutputDTO> todosLosHechos = new ArrayList<>();
        todosLosHechos.addAll(apiDesastresService.getAllDesastresPaginados());
        todosLosHechos.addAll(apiMetaMapaService.getHechosWhitFilters(null,null,null));//ojo, ver
        return todosLosHechos;
    }
}
