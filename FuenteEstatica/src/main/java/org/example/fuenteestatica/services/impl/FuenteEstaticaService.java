package org.example.fuenteestatica.services.impl;

import org.example.fuenteestatica.models.dtos.output.HechoOutputDTO;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.repositories.IFuenteCsvRepository;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FuenteEstaticaService implements IFuenteEstaticaService {
    IFuenteCsvRepository fuenteCSVRepository;

    public FuenteEstaticaService(IFuenteCsvRepository fuenteCSVRepository) {
        this.fuenteCSVRepository = fuenteCSVRepository;
    }

    @Override
    public List<HechoOutputDTO> findAll(){
        List<Hecho> hechos = fuenteCSVRepository.obtenerHechos();
        return hechos.stream().map(hecho-> new HechoOutputDTO(
                hecho.getTitulo(),
                hecho.getDescripcion(),
                hecho.getCategoria(),
                hecho.getLat(),
                hecho.getLon(),
                hecho.getFecha()
        )).collect(Collectors.toList());
    }
}
