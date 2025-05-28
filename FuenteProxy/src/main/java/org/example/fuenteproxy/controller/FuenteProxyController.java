package org.example.fuenteproxy.controller;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IIntegradorService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

// Esta es mi api rest, consume a los services de las apis
@RestController
public class FuenteProxyController {
    private final IIntegradorService integrador;
    private final IMetaMapaService metaMapa; // preguntar

    public FuenteProxyController(IIntegradorService integradorService, IMetaMapaService metaMapaService) {
        this.integrador = integradorService;
        this.metaMapa = metaMapaService;
        // agregar metamapa
    }

    public Mono<List<HechoOutputDTO>> getHechosWithParams(@RequestParam(required = false) String categoria,
                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_desde,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_hasta,
                                                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_desde,
                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_hasta) {
        return metaMapa.getHechosWithFilters(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta);
    }

    @GetMapping("/hechos")
    public Mono<List<HechoOutputDTO>> obtenerTodosLosHechos(){
        return integrador.obtenerTodosIntegrados();
    }
}
