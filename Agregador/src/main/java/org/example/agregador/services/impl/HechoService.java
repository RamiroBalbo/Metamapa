package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.ArrayList;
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


    @Override
    public HechoOutputDTO findById(UUID id) {

        return hechoOutputDTO(hechoRepository.findById(id));
    }

    @Override
    public List<HechoOutputDTO> findAll() {

        return hechoRepository.findAll().stream().map(this::hechoOutputDTO).toList();
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        return getHechoOutputDTO(hecho);
    }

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

        List<HechoDinamicoInputDTO> dinamicos = webClient.get().
                uri("/api/fuenteDinamica/hechos")
                .retrieve().bodyToFlux(HechoDinamicoInputDTO.class)
                .collectList().block();

        List<HechoEstaticoOutputDTO> estaticos = webClient.get()
                .uri("/api/fuenteEstatica/hechos")
                .retrieve()
                .bodyToFlux(HechoEstaticoOutputDTO.class)
                .collectList()
                .block();

        List<Hecho> hechosDesastres = null;
        List<Hecho> hechosDinamicos = null;
        List<Hecho> hechosEstaticos = null;
        if (desastres != null) {
            hechosDesastres = desastres.stream().map(this::DesastreAHecho).toList();
        }
        if(dinamicos != null) {
            hechosDinamicos = dinamicos.stream().map(this::DinamicoAHecho).toList();
        }
        if(estaticos != null) {
            hechosEstaticos = estaticos.stream().map(this::EstaticoAHecho).toList();
        }


        List<Hecho> hechos = new ArrayList<>();
        assert hechosDesastres != null;
        hechos.addAll(hechosDesastres);
        assert hechosDinamicos != null;
        hechos.addAll(hechosDinamicos);
        assert hechosEstaticos != null;
        hechos.addAll(hechosEstaticos);

        return hechos;
    }

    private Hecho EstaticoAHecho(HechoEstaticoOutputDTO hechoEstaticoOutputDTO) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(hechoEstaticoOutputDTO.getTitulo());
        hecho.setDescripcion(hechoEstaticoOutputDTO.getDescripcion());
        hecho.setCategoria(hechoEstaticoOutputDTO.getCategoria());
        hecho.setLat(hechoEstaticoOutputDTO.getLat());
        hecho.setLon(hechoEstaticoOutputDTO.getLon());
        hecho.setFechaDelAcontecimiento(hechoEstaticoOutputDTO.getFecha());
        hecho.setId(UUID.randomUUID());
        hecho.setFechaDeCarga(LocalDate.now());
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.dataSet);

        return hecho;
    }

    private Hecho DesastreAHecho(ApiDesastreDTO desastre) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(desastre.getTitulo());
        hecho.setDescripcion(desastre.getDescripcion());
        hecho.setCategoria(desastre.getCategoria());
        hecho.setLat(desastre.getLatitud());
        hecho.setLon(desastre.getLongitud());
        hecho.setFechaDelAcontecimiento(desastre.getFecha_hecho());
        hecho.setId(UUID.randomUUID());
        hecho.setFechaDeCarga(LocalDate.now());
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.proxy);


        return hecho;
    }

    private Hecho DinamicoAHecho(HechoDinamicoInputDTO hechoDinamicoInputDTO) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(hechoDinamicoInputDTO.getTitulo());
        hecho.setDescripcion(hechoDinamicoInputDTO.getDescripcion());
        hecho.setCategoria(hechoDinamicoInputDTO.getCategoria());
        hecho.setLat(hechoDinamicoInputDTO.getLat());
        hecho.setLon(hechoDinamicoInputDTO.getLon());
        hecho.setFechaDelAcontecimiento(hechoDinamicoInputDTO.getFechaDelAcontecimiento());
        hecho.setFechaDeCarga(hechoDinamicoInputDTO.getFechaDeCarga());
        hecho.setId(hechoDinamicoInputDTO.getId());
        hecho.setOrigen(Origen.contribuyente);

        return hecho;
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
