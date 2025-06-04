package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IDesastresService {
    List<Hecho> getDesastres(Integer pagina, Integer cantidad);
    List<Hecho> getAllDesastresPaginados();
    Mono<DesastresDTO> getDesastreById(Long id);
}