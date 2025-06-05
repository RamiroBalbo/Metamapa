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

import java.io.IOException;
import java.util.List;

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
    public void reloadData() {
        List<FuenteEstatica> fuentes = (List<FuenteEstatica>) fuenteRepository.findAll();

        for (FuenteEstatica fuente : fuentes) {
            List<Hecho> hechos = fuente.importHechosFromFile();

            //TODO: Verificar que no sean iguales
            List<Hecho> hechosCargados = (List<Hecho>) hechoRepository.findAll();

            List<Hecho> nuevos = hechos.stream()
                    .filter(hecho -> !titulosExistentes.contains(hecho.getTitulo()))
                    .toList();

            hechoRepository.saveAll(nuevos);
        }
    }

    //TODO: Implementar manejo de errores
    @Override
    public List<HechoOutputDTO> findAll() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();

        return hechos.stream().map(hecho -> mapperDTO.map(hecho, HechoOutputDTO.class)).toList();
    }

}
