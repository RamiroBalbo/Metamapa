package org.example.fuenteproxy.controllers;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IHechoService;
import org.example.fuenteproxy.services.impl.HechoService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechosproxy")
public class FuenteProxyController {
    private static final Logger logger = LoggerFactory.getLogger(FuenteProxyController.class);

    @Autowired
    private IHechoService hechoService;

    @GetMapping
    public ResponseEntity<List<HechoOutputDTO>> getHechos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_reporte_hasta,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fecha_acontecimiento_hasta
    ) {
        try {
            List<HechoOutputDTO> hechos;

            if (categoria != null || fecha_reporte_desde != null || fecha_reporte_hasta != null ||
                    fecha_acontecimiento_desde != null || fecha_acontecimiento_hasta != null) {
                hechos = hechoService.getHechosWithFilters(
                        categoria, fecha_reporte_desde, fecha_reporte_hasta,
                        fecha_acontecimiento_desde, fecha_acontecimiento_hasta
                );
            } else {
                hechos = hechoService.obtenerHechosPersistidos();
            }

            if (hechos == null || hechos.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(hechos);

        } catch (Exception e) {
            logger.error("Error al obtener hechos", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<HechoOutputDTO> getHechoById(@PathVariable UUID id) {
        try {
            HechoOutputDTO hecho = hechoService.getHechoById(id);
            return ResponseEntity.ok(hecho);
        } catch (NotFoundException e) {
            logger.error("Error al obtener hecho", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            logger.error("Error inesperado al obtener hecho", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); //
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHechoById(@PathVariable UUID id) {
        try {
            hechoService.deleteHechoById(id);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            logger.error("Error al borrar hecho", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            logger.error("Error inesperado al borrar hecho", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping()
    public void cargarHechos(){
        hechoService.obtenerMasHechosDeApis();
    }


}


