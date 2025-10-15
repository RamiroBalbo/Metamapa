package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.HechoProxyDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.services.ICategoriaService;
import org.example.agregador.services.IUbicacionService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Service
public class ImportadorDeFuentes implements IimportadorDeFuentes {

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private ICategoriaService categoriaService;

    public List<Hecho> traerHechosDeFuentes() {
        List<Hecho> hechosProxy = templateTraerHechosFuente(
                "http://localhost:8082",
                HechoProxyDTO.class,
                this::ProxyAHecho
        );

        List<Hecho> hechosDinamicos = templateTraerHechosFuente(
                "http://localhost:8083",
                HechoDinamicoInputDTO.class,
                this::DinamicoAHecho
        );

        List<Hecho> hechosEstaticos = templateTraerHechosFuente(
                "http://localhost:8081",
                HechoEstaticoInputDTO.class,
                this::EstaticoAHecho
        );

        List<Hecho> hechos = new ArrayList<>();
        hechos.addAll(hechosProxy);
        hechos.addAll(hechosDinamicos);
        hechos.addAll(hechosEstaticos);

        return hechos;
    }

    private <T> List<Hecho> templateTraerHechosFuente(String baseUrl, Class<T> dtoClass, Function<T, Hecho> mapper) {
        List<T> dtos = WebClient.create(baseUrl)
                .get()
                .uri("/hechos")
                .retrieve()
                .bodyToFlux(dtoClass)
                .collectList()
                .block();

        if (dtos != null) {
            return dtos.stream().map(mapper).toList();
        }

        return new ArrayList<>();
    }

    Hecho EstaticoAHecho(HechoEstaticoInputDTO hechoEstaticoInputDTO) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(hechoEstaticoInputDTO.getTitulo());
        hecho.setDescripcion(hechoEstaticoInputDTO.getDescripcion());
        hecho.setCategoria(categoriaService.create(hechoEstaticoInputDTO.getCategoria()));

        UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(hechoEstaticoInputDTO.getLatitud(), hechoEstaticoInputDTO.getLongitud());
        hecho.setUbicacion(ubicacionService.create(ubicacionDTO));

        hecho.setFechaDelAcontecimiento(hechoEstaticoInputDTO.getFecha());
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.dataSet);

        return hecho;
    }

    Hecho ProxyAHecho(HechoProxyDTO desastre) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(desastre.getTitulo());
        hecho.setDescripcion(desastre.getDescripcion());
        hecho.setCategoria(categoriaService.create(desastre.getCategoria()));

        UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(desastre.getLatitud(), desastre.getLongitud());
        ubicacionDTO.setLatitud(desastre.getLatitud());
        ubicacionDTO.setLongitud(desastre.getLongitud());

        hecho.setUbicacion(ubicacionService.create(ubicacionDTO));

        hecho.setFechaDelAcontecimiento(desastre.getFecha_hecho());
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.proxy);


        return hecho;
    }

    Hecho DinamicoAHecho(HechoDinamicoInputDTO hechoDinamicoInputDTO) {
        Hecho hecho = new Hecho();
        hecho.setTitulo(hechoDinamicoInputDTO.getTitulo());
        hecho.setDescripcion(hechoDinamicoInputDTO.getDescripcion());
        hecho.setCategoria(categoriaService.create(hechoDinamicoInputDTO.getCategoria()));

        hecho.setUbicacion(ubicacionService.create(hechoDinamicoInputDTO.getUbicacionDTO()));

        hecho.setFechaDelAcontecimiento(hechoDinamicoInputDTO.getFechaDelAcontecimiento());
        hecho.setFechaDeCarga(hechoDinamicoInputDTO.getFechaDeCarga());
        hecho.setHechoDenunciado(false);
        hecho.setOrigen(Origen.contribuyente);
        hecho.setMultimediaPaths(hechoDinamicoInputDTO.getMultimediaPaths());

        return hecho;
    }
}
