package org.example.fuenteproxy.controllers;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;

// Esta es mi api rest, consume a los services de las apis
@RestController
@RequestMapping("/hechos")
public class FuenteProxyController {

    @Autowired
    private IHechoService hechoService;

    public FuenteProxyController(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    public List<HechoOutputDTO> getHechosWithParams(@RequestParam(required = false) String categoria,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_desde,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_hasta,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_desde,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_hasta) {
        return hechoService.getHechosWithFilters(categoria,fecha_reporte_desde,fecha_reporte_hasta,fecha_acontecimiento_desde,fecha_acontecimiento_hasta);
    } //SACAR HECHO

    public List<HechoOutputDTO> obtenerTodosLosHechos(){
        return hechoService.obtenerHechosPersistidos();
    }
}
