package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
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

    //Algoritmos de consenso

    @Scheduled(cron = "0 1 1 * * *")
    public void ejecutarAlgoritmoDeMultiplesMenciones() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        if (hechos.isEmpty()) {
            throw new NotFoundException("El repositorio de hechos no contiene ninguno");
        }
        //List<Hecho> ejecutarAlgoritmo(2);
    }

    @Scheduled(cron = "0 2 1 * * *")
    public void ejecutarAlgoritmoMayoriaSimple() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        if (hechos.isEmpty()) {
            throw new NotFoundException("El repositorio de hechos no contiene ninguno");
        }
        // cantidadFuentesTotales / 2 y redondes para arriba
        //List<Hecho> ejecutarAlgoritmo();
    }

    @Scheduled(cron = "0 3 1 * * *")
    public void ejecutarAlgoritmoAbsoluto() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        if (hechos.isEmpty()) {
            throw new NotFoundException("El repositorio de hechos no contiene ninguno");
        }
        //List<Hecho> ejecutarAlgoritmo(TODAS);
    }

    private List<Hecho> ejecutarAlgoritmo(Integer cantidadDeFuentes) {
        //TODO
        return null;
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
