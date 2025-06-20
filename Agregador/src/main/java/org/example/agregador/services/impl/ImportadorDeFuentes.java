package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.services.IimportadorDeFuentes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ImportadorDeFuentes implements IimportadorDeFuentes {

    private final WebClient webClient;

    @Autowired
    public ImportadorDeFuentes(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
    }

    public List<Hecho> traerHechosDeFuentes () {
        List<Hecho> desastres = traerDesastres();
        List<Hecho> dinamicos = traerHechosDinamicos();
        List<Hecho> estaticos = traerHechosEstaticos();


        List<Hecho> hechos = new ArrayList<>();
        assert desastres != null;
        hechos.addAll(desastres);
        assert dinamicos != null;
        hechos.addAll(dinamicos);
        assert estaticos != null;
        hechos.addAll(estaticos);

        return hechos;
    }

    List<Hecho> traerDesastres() {

        List<ApiDesastreDTO> desastresDTOs = webClient.get().uri("/api/fuenteProxy/hechos").retrieve().bodyToFlux(ApiDesastreDTO.class).collectList().block();

        List<Hecho> hechosDesastres = new ArrayList<>();

        if (desastresDTOs != null) {
            hechosDesastres = desastresDTOs.stream().map(this::DesastreAHecho).toList();
        }

        return hechosDesastres;
    }

    List<Hecho> traerHechosDinamicos() {

        List<HechoDinamicoInputDTO> dinamicosDTOs = webClient.get().uri("/api/fuenteDinamica/hechos").retrieve().bodyToFlux(HechoDinamicoInputDTO.class).collectList().block();

        List<Hecho> hechosDinamicos = new ArrayList<>();

        if (dinamicosDTOs != null) {
            hechosDinamicos = dinamicosDTOs.stream().map(this::DinamicoAHecho).toList();
        }

        return hechosDinamicos;
    }

    List<Hecho> traerHechosEstaticos() {

        List<HechoEstaticoInputDTO> estaticosDTOs = webClient.get().uri("/api/fuenteEstatica/hechos").retrieve().bodyToFlux(HechoEstaticoInputDTO.class).collectList().block();

        List<Hecho> hechosEstaticos = new ArrayList<>();

        if (estaticosDTOs != null) {
            hechosEstaticos = estaticosDTOs.stream().map(this::EstaticoAHecho).toList();
        }

        return hechosEstaticos;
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
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.contribuyente);

        return hecho;
    }
}
