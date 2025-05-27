package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionService coleccionService;

    private WebClient webClient;

    @Autowired
    public HechoService(WebClient.Builder webClientBuilder, IHechoRepository hechoRepository) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
        this.hechoRepository = hechoRepository;
    }


    @Override   //TODO: NO CREO QUE LOS OVERRIDES SON NECESARIOS
    public HechoOutputDTO findById(UUID id) {

        return hechoOutputDTO(hechoRepository.findById(id));
    }

    @Override
    public List<HechoOutputDTO> findAll() {

        return hechoRepository.findAll().stream().map(this::hechoOutputDTO).toList();
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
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
    } //TODO: codigo repetido con ColeccionService, considerar pasar logica a otro lado(quizas un objeto maper)

    @Scheduled(cron = "0 0 * * * *")
    public void actualizarHechos () {
        List<Hecho> hechosNuevos = traerHechosNuevos();
        hechoRepository.saveAll(hechosNuevos);

        coleccionService.updateAll(hechosNuevos);
    }

    private List<Hecho> traerHechosNuevos () {
        List<ApiDesastreDTO> desastres = webClient.get()
                .uri("/api/desastres")
                .retrieve()
                .bodyToFlux(ApiDesastreDTO.class)
                .collectList()
                .block();

        List<>

        //TODO: SETEAR ORIGENES DE LOS HECHOS,Y PEDIRLE HECHOS A FUENTE DINAMICA Y ESTATICA

        List<Hecho> hechos = null;
        if (desastres != null) {
            hechos = desastres.stream().map(this::desastreAHecho).toList();
        }

        return hechos;
    }

    private Hecho desastreAHecho(ApiDesastreDTO desastre) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(desastre.getTitulo());
        hecho.setDescripcion(desastre.getDescripcion());
        hecho.setCategoria(desastre.getCategoria());
        hecho.setLat(desastre.getLatitud());
        hecho.setLon(desastre.getLongitud());
        hecho.setFechaDelAcontecimiento(desastre.getFecha_hecho());

        return hecho;
    }
}
