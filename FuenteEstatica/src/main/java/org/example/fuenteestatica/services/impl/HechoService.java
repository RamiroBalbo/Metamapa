package org.example.fuenteestatica.services.impl;

import org.apache.catalina.mapper.Mapper;
import org.example.fuenteestatica.models.entities.FuenteEstatica;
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
    public Mono<Void> reloadData() throws IOException {
        List<FuenteEstatica> fuentes = (List<FuenteEstatica>) fuenteRepository.findAll();

        List<Hecho> hechosExistentes = (List<Hecho>) hechoRepository.findAll();
        Set<String> titulosExistentes= hechosExistentes.stream().map(Hecho::getTitulo).collect(Collectors.toSet());

        for (FuenteEstatica fuente : fuentes) {
            List<Hecho> hechos = fuente.importHechosFromFile();

            List<Hecho> nuevos = hechos.stream()
                    .filter(hecho -> !titulosExistentes.contains(hecho.getTitulo()))
                    .toList();
            hechoRepository.saveAll(nuevos);
            titulosExistentes.addAll(nuevos.stream().map(Hecho::getTitulo).toList());
        }
        return null;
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
