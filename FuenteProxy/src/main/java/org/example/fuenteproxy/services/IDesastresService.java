package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IDesastresService {
    List<HechoOutputDTO> getDesastres(Integer pagina, Integer cantidad);
    List<HechoOutputDTO> getAllDesastresPaginados();
    Mono<DesastresDTO> getDesastreById(Long id);
}
