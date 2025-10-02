package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public interface IHechoService {
    void obtenerMasHechosDeApis();
    List<HechoOutputDTO> obtenerHechosPersistidos();
    List<HechoOutputDTO> getHechosWithFilters(String categoria,
                                                     ZonedDateTime fecha_reporte_desde,
                                                     ZonedDateTime fecha_reporte_hasta,
                                                     ZonedDateTime fecha_acontecimiento_desde,
                                                     ZonedDateTime fecha_acontecimiento_hasta);
    //Mono<Void> reloadData();
    void deleteHechoById(UUID id);
    HechoOutputDTO getHechoById(UUID id);
}
