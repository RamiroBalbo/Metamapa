package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;

public interface IHechoService {
    List<Hecho> obtenerHechosDeApis();
    List<HechoOutputDTO> obtenerHechosPersistidos();
    List<HechoOutputDTO> getHechosWithFilters(String categoria,
                                                     ZonedDateTime fecha_reporte_desde,
                                                     ZonedDateTime fecha_reporte_hasta,
                                                     ZonedDateTime fecha_acontecimiento_desde,
                                                     ZonedDateTime fecha_acontecimiento_hasta);
    Mono<Void> reloadData();
}
