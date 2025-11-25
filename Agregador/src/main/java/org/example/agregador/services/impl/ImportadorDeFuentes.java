package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.HechoProxyDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.Personas.Persona;
import org.example.agregador.models.repositories.IContribuyenteRepository;
import org.example.agregador.services.ICategoriaService;
import org.example.agregador.services.IUbicacionService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntConsumer;

@Service
public class ImportadorDeFuentes implements IimportadorDeFuentes {

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private ICategoriaService categoriaService;

    @Autowired
    private IContribuyenteRepository contribuyenteRepository;

    @Value("${dinamica.url}") String dinamicaUrl;
    @Value("${estatica.url}") String estaticaUrl;
    @Value("${proxy.url}") String proxyUrl;

    public List<Hecho> traerHechosDeFuentes() {
        List<Hecho> hechosProxy = templateTraerHechosFuente(
                proxyUrl,
                HechoProxyDTO.class,
                this::ProxyAHecho
        );

        List<Hecho> hechosDinamicos = templateTraerHechosFuente(
                dinamicaUrl,
                HechoDinamicoInputDTO.class,
                this::DinamicoAHecho
        );

        List<Hecho> hechosEstaticos = templateTraerHechosFuente(
                estaticaUrl,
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
        List<T> dtos;
        try {
            dtos = WebClient.create(baseUrl)
                    .get()
                    .uri("/hechos")
                    .retrieve()
                    .bodyToFlux(dtoClass)
                    .collectList()
                    .block();

        } catch (WebClientRequestException e) {

            System.err.println("ADVERTENCIA: No se pudo conectar a la fuente de datos: " + baseUrl + ". Error: " + e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("ERROR inesperado al traer hechos de: " + baseUrl + ". Error: " + e.getMessage());
            return new ArrayList<>();
        }

        if (dtos != null) {
            return dtos.stream()
                    .map(mapper)
                    .filter(Objects::nonNull)
                    .toList();
        }

        return new ArrayList<>();
    }

    Hecho EstaticoAHecho(HechoEstaticoInputDTO hechoEstaticoInputDTO) {
        try{
            Hecho hecho = new Hecho();
            hecho.setTitulo(hechoEstaticoInputDTO.getTitulo());
            hecho.setDescripcion(hechoEstaticoInputDTO.getDescripcion());
            hecho.setCategoria(categoriaService.create(hechoEstaticoInputDTO.getCategoria()));

            UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(hechoEstaticoInputDTO.getLat(), hechoEstaticoInputDTO.getLon());
            hecho.setUbicacion(ubicacionService.create(ubicacionDTO));

            hecho.setFechaDelAcontecimiento(hechoEstaticoInputDTO.getFecha());
            hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
            hecho.setHechoDenunciado(false);
            hecho.setOrigen(Origen.dataSet);

            return hecho;
        } catch (Exception e) {
            System.err.println("ADVERTENCIA: No se pudo importar hecho Estático '" + hechoEstaticoInputDTO.getTitulo() + "'. Causa: " + e.getMessage());
            return null;
        }
    }

    Hecho ProxyAHecho(HechoProxyDTO desastre) {

        try{
            Hecho hecho = new Hecho();
            hecho.setTitulo(desastre.getTitulo());
            hecho.setDescripcion(desastre.getDescripcion());
            hecho.setCategoria(categoriaService.create(desastre.getCategoria()));

            UbicacionInputDTO ubicacionDTO = new UbicacionInputDTO(desastre.getLat(), desastre.getLon());
            ubicacionDTO.setLatitud(desastre.getLat());
            ubicacionDTO.setLongitud(desastre.getLon());

            hecho.setUbicacion(ubicacionService.create(ubicacionDTO));

            hecho.setFechaDelAcontecimiento(desastre.getFechaDeAcontecimiento());
            hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
            hecho.setHechoDenunciado(false);
            hecho.setOrigen(Origen.proxy);

            return hecho;

        } catch (Exception e) {
            System.err.println("ADVERTENCIA: No se pudo importar hecho de Proxy '" + desastre.getTitulo() + "'. Causa: " + e.getMessage());
            return null;
        }

    }

    Hecho DinamicoAHecho(HechoDinamicoInputDTO hechoDinamicoInputDTO) {
        try{
            Hecho hecho = new Hecho();
            hecho.setTitulo(hechoDinamicoInputDTO.getTitulo());
            hecho.setDescripcion(hechoDinamicoInputDTO.getDescripcion());
            hecho.setCategoria(categoriaService.create(hechoDinamicoInputDTO.getCategoria()));

            Persona contribuyente = contribuyenteRepository.findById(hechoDinamicoInputDTO.getIdContribuyente()).orElse(null);
            if (contribuyente == null) {
                contribuyente = new Persona();
                contribuyente.setId(hechoDinamicoInputDTO.getIdContribuyente());
                contribuyenteRepository.save(contribuyente);
            }
            hecho.setContribuyente(contribuyente);

            hecho.setUbicacion(ubicacionService.create(hechoDinamicoInputDTO.getUbicacionDTO()));

            hecho.setFechaDelAcontecimiento(hechoDinamicoInputDTO.getFechaDelAcontecimiento());
            hecho.setFechaDeCarga(hechoDinamicoInputDTO.getFechaDeCarga());
            hecho.setHechoDenunciado(false);
            hecho.setOrigen(Origen.contribuyente);
            hecho.setMultimediaPaths(hechoDinamicoInputDTO.getMultimediaPaths());

            System.out.println("======================================================================================");
            System.out.println("Hecho Dinamico: " + hecho);

            return hecho;
        } catch (Exception e) {
            System.err.println("ADVERTENCIA: No se pudo importar hecho Dinámico '" + hechoDinamicoInputDTO.getTitulo() + "'. Causa: " + e.getMessage());
            return null;
        }
    }
}
