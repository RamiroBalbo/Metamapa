package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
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
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionService coleccionService;

    private WebClient webClient;

    @Autowired
    public HechoService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
    }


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
        List<Hecho> hechosNuevos = traerHechosNuevos();
        hechoRepository.saveAll(hechosNuevos);

        coleccionService.updateAll(hechosNuevos);
    }

    private List<Hecho> traerHechosNuevos () {
        List<ApiDesastreDTO> desastres = traerDesastres();
        List<HechoDinamicoInputDTO> dinamicos = traerHechosDinamicos();
        List<HechoEstaticoInputDTO> estaticos = traerHechosEstaticos();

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

    List<ApiDesastreDTO> traerDesastres() {
        return webClient.get()
                .uri("/api/desastres")
                .retrieve()
                .bodyToFlux(ApiDesastreDTO.class)
                .collectList()
                .block();
    }

    List<HechoDinamicoInputDTO> traerHechosDinamicos() {
        return webClient.get()
                .uri("/api/fuenteDinamica/hechos")
                .retrieve()
                .bodyToFlux(HechoDinamicoInputDTO.class)
                .collectList()
                .block();
    }

    List<HechoEstaticoInputDTO> traerHechosEstaticos() {
        return webClient.get()
                .uri("/api/fuenteEstatica/hechos")
                .retrieve()
                .bodyToFlux(HechoEstaticoInputDTO.class)
                .collectList()
                .block();
    }

    Hecho EstaticoAHecho(HechoEstaticoInputDTO hechoEstaticoInputDTO) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(hechoEstaticoInputDTO.getTitulo());
        hecho.setDescripcion(hechoEstaticoInputDTO.getDescripcion());
        hecho.setCategoria(hechoEstaticoInputDTO.getCategoria());
        hecho.setLat(hechoEstaticoInputDTO.getLat());
        hecho.setLon(hechoEstaticoInputDTO.getLon());
        hecho.setFechaDelAcontecimiento(hechoEstaticoInputDTO.getFecha());
        hecho.setId(UUID.randomUUID());
        hecho.setFechaDeCarga(LocalDate.now());
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.dataSet);

        return hecho;
    }

    Hecho DesastreAHecho(ApiDesastreDTO desastre) {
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

    Hecho DinamicoAHecho(HechoDinamicoInputDTO hechoDinamicoInputDTO) {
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
