package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IDesastresService {
    Mono<List<HechoOutputDTO>> getDesastres(Integer pagina, Integer cantidad);
    Mono<List<HechoOutputDTO>> getAllDesastresPaginados();
    Mono<DesastresDTO> getDesastreById(Long id);
}