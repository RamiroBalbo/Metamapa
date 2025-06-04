package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.metaMapa.ColeccionDTO;
import org.example.fuenteproxy.models.dtos.metaMapa.HechoInputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.List;

public interface IMetaMapaService {
    List<Hecho> getHechosWithFilters(String categoria, LocalDate fecha_reporte_desde,
                                            LocalDate fecha_reporte_hasta,
                                            LocalDate fecha_acontecimiento_desde,
                                            LocalDate fecha_acontecimiento_hasta);
    Flux<ColeccionDTO> getCollections();
    Flux<HechoInputDTO> getHechoInCollectionByID(Integer id);
}

