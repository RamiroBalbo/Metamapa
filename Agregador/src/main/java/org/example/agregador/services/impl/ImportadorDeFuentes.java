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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

@Service
public class ImportadorDeFuentes implements IimportadorDeFuentes {

    private static final Logger logger = LoggerFactory.getLogger(ImportadorDeFuentes.class);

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
        logger.info("Iniciando proceso de importación de hechos desde fuentes externas.");
        long startTime = System.currentTimeMillis();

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

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Proceso de importación finalizado. Total hechos recuperados: {} (Proxy: {}, Dinámico: {}, Estático: {}). Tiempo total: {} ms",
                hechos.size(), hechosProxy.size(), hechosDinamicos.size(), hechosEstaticos.size(), endTime);

        return hechos;
    }

    private <T> List<Hecho> templateTraerHechosFuente(String baseUrl, Class<T> dtoClass, Function<T, Hecho> mapper) {
        logger.info("Consultando fuente de datos: {}", baseUrl);
        long startTime = System.currentTimeMillis();
        List<T> dtos;

        try {
            dtos = WebClient.create(baseUrl)
                    .get()
                    .uri("/hechos")
                    .retrieve()
                    .bodyToFlux(dtoClass)
                    .collectList()
                    .block();

            if (dtos == null) {
                logger.warn("La fuente {} devolvió una lista nula.", baseUrl);
                return new ArrayList<>();
            }

            logger.info("Se recuperaron {} registros crudos de {}. Procesando mapeo...", dtos.size(), baseUrl);

            List<Hecho> result = dtos.stream()
                    .map(mapper)
                    .filter(Objects::nonNull)
                    .toList();

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Finalizado procesamiento de {}. Hechos válidos: {}. Tiempo: {} ms", baseUrl, result.size(), endTime);

            return result;

        } catch (WebClientRequestException e) {
            logger.warn("No se pudo conectar a la fuente de datos: {}. Error: {}", baseUrl, e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            logger.error("Error inesperado al traer hechos de: {}. Error: {}", baseUrl, e.getMessage(), e);
            return new ArrayList<>();
        }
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
            logger.error("Error al importar hecho Estático '{}'. Causa: {}", hechoEstaticoInputDTO.getTitulo(), e.getMessage());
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
            logger.error("Error al importar hecho de Proxy '{}'. Causa: {}", desastre.getTitulo(), e.getMessage());
            return null;
        }
    }

    Hecho DinamicoAHecho(HechoDinamicoInputDTO hechoDinamicoInputDTO) {
        try{
            Hecho hecho = new Hecho();
            hecho.setTitulo(hechoDinamicoInputDTO.getTitulo());
            hecho.setDescripcion(hechoDinamicoInputDTO.getDescripcion());
            hecho.setCategoria(categoriaService.create(hechoDinamicoInputDTO.getCategoria()));

            Persona contribuyente = null;
            if (hechoDinamicoInputDTO.getIdContribuyente() != null) {

                if(contribuyenteRepository.existsById(hechoDinamicoInputDTO.getIdContribuyente())) {
                    contribuyente = contribuyenteRepository.findById(hechoDinamicoInputDTO.getIdContribuyente()).orElse(null);
                } else {
                    contribuyente = new Persona();
                    contribuyente.setId(hechoDinamicoInputDTO.getIdContribuyente());
                }
                if (contribuyente != null) {
                    try {
                        contribuyenteRepository.save(contribuyente);
                    } catch (Exception e) {
                        logger.info(e.getMessage());
                    }
                }
                logger.debug("Nuevo contribuyente registrado ID: {}", hechoDinamicoInputDTO.getIdContribuyente());
            }
            hecho.setContribuyente(contribuyente);

            hecho.setUbicacion(ubicacionService.create(hechoDinamicoInputDTO.getUbicacionDTO()));

            hecho.setFechaDelAcontecimiento(hechoDinamicoInputDTO.getFechaDelAcontecimiento());
            hecho.setFechaDeCarga(hechoDinamicoInputDTO.getFechaDeCarga());
            hecho.setHechoDenunciado(false);
            hecho.setOrigen(Origen.contribuyente);
            hecho.setMultimediaPaths(hechoDinamicoInputDTO.getMultimediaPaths());

            logger.debug("Hecho Dinámico procesado correctamente: {}", hecho.getTitulo());

            return hecho;
        } catch (Exception e) {
            logger.error("Error al importar hecho Dinámico '{}'. Causa: {}", hechoDinamicoInputDTO.getTitulo(), e.getMessage());
            return null;
        }
    }
}