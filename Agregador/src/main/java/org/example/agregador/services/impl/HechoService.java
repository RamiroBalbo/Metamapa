package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionService coleccionService;
    @Autowired
    private IimportadorDeFuentes importadorDeFuentes;

    @Override
    public HechoOutputDTO findById(UUID id) {
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hecho de id: " + id + " no encontrado"));
        return hechoOutputDTO(hecho);
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        Iterable<Hecho> iterable = hechoRepository.findAll();
        return StreamSupport.stream(iterable.spliterator(), false)
                .map(this::hechoOutputDTO)
                .collect(Collectors.toList());
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        return getHechoOutputDTO(hecho);
    }

    @Scheduled(cron = "0 0 * * * *")
    public void actualizarHechos () {
        List<Hecho> hechosNuevos = importadorDeFuentes.traerHechosDeFuentes();      //TODO: verificar que los hechos de proxy, estatica y dinamica son nuevos
        hechoRepository.saveAll(hechosNuevos);

        coleccionService.updateAll(hechosNuevos);
    }

    static HechoOutputDTO getHechoOutputDTO(Hecho hecho) {
        HechoOutputDTO hechoOutputDTO = new HechoOutputDTO();
        hechoOutputDTO.setId(hecho.getId());
        hechoOutputDTO.setTitulo(hecho.getTitulo());
        hechoOutputDTO.setDescripcion(hecho.getDescripcion());
        hechoOutputDTO.setCategoria(hecho.getCategoria());
        hechoOutputDTO.setFechaDeCarga(hecho.getFechaDeCarga());
        hechoOutputDTO.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        hechoOutputDTO.setLat(hecho.getLat());
        hechoOutputDTO.setLon(hecho.getLon());
        hechoOutputDTO.setOrigen(hecho.getOrigen());

        return hechoOutputDTO;
    }

}
