package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IIntegradorService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Service
public class IntegradorService implements IIntegradorService {
    private IDesastresService desastresService;
    private IMetaMapaService metaMapaService;

    public IntegradorService(IDesastresService serviceDesastres,IMetaMapaService serviceMetaMapa) {
        this.desastresService = serviceDesastres;
        this.metaMapaService=serviceMetaMapa;
    }

    @Override
    public Mono<List<HechoOutputDTO>> obtenerTodosIntegrados() {
        Mono<List<HechoOutputDTO>> todosLosDesastres = desastresService.getAllDesastresPaginados();
        Mono<List<HechoOutputDTO>> hechos = metaMapaService.getHechosWithFilters(null, null, null, null, null);//ojo, ver

        return Mono.zip(todosLosDesastres, hechos).map(tuple -> {
            List<HechoOutputDTO> hechosYdesastres = new ArrayList<>();
            hechosYdesastres.addAll(tuple.getT1());
            hechosYdesastres.addAll(tuple.getT2());
            return hechosYdesastres;
        });
    }
}
