package org.example.fuenteproxy.controller;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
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

    public Mono<List<HechoOutputDTO>> getHechosWithParams(@RequestParam(required = false) String categoria,
                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_desde,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_hasta,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_desde,
                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_hasta) {
        return apiMetaMapaService.getHechosWithFilters(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoOutputDTO>> obtenerTodosLosHechos(){

        Mono<List<HechoOutputDTO>> todosLosDesastres = apiDesastresService.getAllDesastresPaginados();
        Mono<List<HechoOutputDTO>> hechos = apiMetaMapaService.getHechosWithFilters(null,null,null,null,null);//ojo, ver

        return Mono.zip(todosLosDesastres,hechos).map(tuple ->{
            List<HechoOutputDTO> hechosYdesastres = new ArrayList<>();
            hechosYdesastres.addAll(tuple.getT1());
            hechosYdesastres.addAll(tuple.getT2());
            return hechosYdesastres;
        });
    }
}
