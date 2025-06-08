package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

public interface IHechoService {
    List<Hecho> obtenerHechosDeApis();
    List<HechoOutputDTO> obtenerHechosPersistidos();
    List<HechoOutputDTO> getHechosWithFilters(String categoria,
                                                     LocalDate fecha_reporte_desde,
                                                     LocalDate fecha_reporte_hasta,
                                                     LocalDate fecha_acontecimiento_desde,
                                                     LocalDate fecha_acontecimiento_hasta);
    Mono<Void> actualizarHechos();
}
