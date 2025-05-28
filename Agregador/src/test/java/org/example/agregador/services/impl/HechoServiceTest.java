package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.services.IColeccionService;
import org.example.fuentedinamica.controllers.HechoController;
import org.example.fuentedinamica.services.IHechoService;
import org.example.fuenteestatica.controller.FuenteEstaticaController;
import org.example.fuenteestatica.services.impl.FuenteEstaticaService;
import org.example.fuenteproxy.controller.FuenteProxyController;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.IIntegradorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


@SpringBootTest
class HechoServiceTest {

    @TestConfiguration
    static class WebClientTestConfig {
        @Bean
        public WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }
    }

    @Autowired
    private HechoService hechoService;

    @Autowired
    private IColeccionService coleccionService;

    @Autowired
    private IColeccionesRepository coleccionRepository;

    @Mock
    private IIntegradorService fuenteProxyService;

    @Mock
    private FuenteEstaticaService fuenteEstaticaService;

    @Mock
    private IHechoService fuenteDinamicaService;


    @Test
    @DisplayName("Si cada fuente da 1 hecho, la coleccion tendra hechos con distintos origenes")
    void ActualizarHechosTest() throws Exception {
        org.example.fuenteproxy.models.dtos.output.HechoOutputDTO desastreDTO
                = new org.example.fuenteproxy.models.dtos.output.HechoOutputDTO
                ("Titulo1","Descripcion1","Categoria1",10.0,10.0, LocalDate.of(2025, 5, 28));

        Mono<List<org.example.fuenteproxy.models.dtos.output.HechoOutputDTO>> desastres = Mono.just(List.of(desastreDTO));

        org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO dinamicoDTO = new org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO();
        dinamicoDTO.setId(UUID.randomUUID());
        dinamicoDTO.setTitulo("Titulo2");
        dinamicoDTO.setDescripcion("Descripcion2");
        dinamicoDTO.setCategoria("Categoria2");
        dinamicoDTO.setLat(10.0);
        dinamicoDTO.setLon(10.0);
        dinamicoDTO.setFechaDelAcontecimiento(LocalDate.of(2025, 5, 28));
        dinamicoDTO.setFechaDeCarga(LocalDate.of(2025, 5, 28));

        List<org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO> dinamicos = List.of(dinamicoDTO);

        org.example.fuenteestatica.models.dtos.output.HechoOutputDTO estaticoDTO =
                new org.example.fuenteestatica.models.dtos.output.HechoOutputDTO
                        ("Titulo3", "Descripcion3", "Categoria3", 10.0, 10.0, LocalDate.of(2025, 5, 28));

        List<org.example.fuenteestatica.models.dtos.output.HechoOutputDTO> estaticos = List.of(estaticoDTO);


        ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO();
        coleccionInputDTO.setTituloColeccion("TituloColeccion");
        coleccionInputDTO.setDescripcionColeccion("DescripcionColeccion");

        when(fuenteProxyService.obtenerTodosIntegrados())
                .thenReturn(desastres);

        when(fuenteDinamicaService.findAll())
                .thenReturn(dinamicos);

        when(fuenteEstaticaService.findAll())
                .thenReturn(estaticos);

        coleccionService.create(coleccionInputDTO);

        hechoService.actualizarHechos();

        Set<Origen> origenes = coleccionRepository.findAll().get(0).getHechos().stream().map(Hecho::getOrigen).collect(Collectors.toSet());

        assertEquals(3, origenes.size(), "Hay 3 origenes diferentes");
    }
}