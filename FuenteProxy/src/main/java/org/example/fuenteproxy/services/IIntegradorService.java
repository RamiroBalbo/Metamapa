package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IIntegradorService {
    public Mono<List<HechoOutputDTO>> obtenerTodosIntegrados();
}
