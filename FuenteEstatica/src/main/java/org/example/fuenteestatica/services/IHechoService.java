package org.example.fuenteestatica.services;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;

public interface IHechoService {
    List<HechoOutputDTO> findAll();

    // Carga hechos nuevos en el repository
    void reloadData() throws IOException;
}
