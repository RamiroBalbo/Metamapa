package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Flux;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;

public interface IMetaMapaService {
    List<Hecho> getHechosWithFilters(String categoria, ZonedDateTime fecha_reporte_desde,
                                            ZonedDateTime fecha_reporte_hasta,
                                            ZonedDateTime fecha_acontecimiento_desde,
                                            ZonedDateTime fecha_acontecimiento_hasta);
    Flux<ColeccionDTO> getCollections();
    Flux<HechoInputDTO> getHechoInCollectionByID(Integer id);
}

