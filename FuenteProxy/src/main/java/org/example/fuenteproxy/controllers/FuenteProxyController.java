package org.example.fuenteproxy.controllers;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// Esta es mi api rest, consume a los services de las apis
@RestController
public class FuenteProxyController {

    @Autowired
    private IHechoService hechoService;

    public FuenteProxyController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    public List<HechoOutputDTO> getHechosWithParams(@RequestParam(required = false) String categoria,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_desde,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_reporte_hasta,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_desde,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha_acontecimiento_hasta) {
        return hechoService.getHechosWithFilters(categoria,fecha_reporte_desde,fecha_reporte_hasta,fecha_acontecimiento_desde,fecha_acontecimiento_hasta);
    } //SACAR HECHO

    @GetMapping("/fuenteProxy/hechos")
    public List<HechoOutputDTO> obtenerTodosLosHechos(){
        return hechoService.obtenerHechosPersistidos();
    }
}
