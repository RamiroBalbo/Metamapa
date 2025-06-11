package org.example.fuenteestatica.services.impl;

import org.example.fuenteestatica.models.repositories.IFuenteRepository;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.repositories.IHechoRepository;
import org.example.fuenteestatica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Import(ModelMapperConfig.class)
@Service
public class HechoService implements IHechoService {

    @Autowired
    private ModelMapper mapperDTO;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IFuenteRepository fuenteRepository;

    // Carga nuevos hechos de las distitntas fuentes al HechoRepository
    @Override
    public Mono<Void> reloadData(){
        return Mono.just(fuenteRepository.findAll()).flatMapMany(fuentes -> {
            List<Hecho> hechosExistentes = (List<Hecho>) hechoRepository.findAll();
            Set<String> titulosExistentes = hechosExistentes.stream().map(Hecho::getTitulo).collect(Collectors.toSet());

            return Flux.fromIterable(fuentes).flatMap(fuente -> {
                List<Hecho> hechos;
                try {
                    hechos = fuente.importHechosFromFile();
                } catch (IOException e) {
                    return Flux.error(new RuntimeException(e));
                }
                List<Hecho> nuevos = hechos.stream()
                        .filter(hecho -> !titulosExistentes.contains(hecho.getTitulo()))
                        .toList();

                hechoRepository.saveAll(nuevos);
                titulosExistentes.addAll(nuevos.stream().map(Hecho::getTitulo).toList());

                return Mono.empty();
            });
        }).then();
    }


    @Override
    public List<HechoOutputDTO> findAll() {
        try {
            List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
            return hechos.stream().map(hecho -> mapperDTO.map(hecho, HechoOutputDTO.class)).toList();
            } catch (Exception e) {
            throw new RuntimeException("Error al encontrar los hechos",e);
        }
    }
}
