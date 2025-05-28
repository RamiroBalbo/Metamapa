package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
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
    private IColeccionService coleccionService;

    @Autowired
    private IColeccionesRepository coleccionRepository;

    @SpyBean
    private HechoService hechoService;

    @Test
    @DisplayName("Si cada fuente da 1 hecho, la coleccion tendra hechos con distintos origenes")
    void ActualizarHechosTest() throws Exception {

        ApiDesastreDTO desastreDTO = new ApiDesastreDTO();
        desastreDTO.setTitulo("Titulo1");
        desastreDTO.setDescripcion("Descripcion1");
        desastreDTO.setCategoria("Categoria1");
        desastreDTO.setLatitud(10.0);
        desastreDTO.setLongitud(10.0);
        desastreDTO.setFecha_hecho(LocalDate.of(2025, 5, 28));

        List<ApiDesastreDTO> desastres = List.of(desastreDTO);

        HechoDinamicoInputDTO dinamicoDTO = new HechoDinamicoInputDTO();
        dinamicoDTO.setId(UUID.randomUUID());
        dinamicoDTO.setTitulo("Titulo2");
        dinamicoDTO.setDescripcion("Descripcion2");
        dinamicoDTO.setCategoria("Categoria2");
        dinamicoDTO.setLat(10.0);
        dinamicoDTO.setLon(10.0);
        dinamicoDTO.setFechaDelAcontecimiento(LocalDate.of(2025, 5, 28));
        dinamicoDTO.setFechaDeCarga(LocalDate.of(2025, 5, 28));

        List<HechoDinamicoInputDTO> dinamicos = List.of(dinamicoDTO);

        HechoEstaticoInputDTO estaticoDTO = new HechoEstaticoInputDTO();
        dinamicoDTO.setId(UUID.randomUUID());
        dinamicoDTO.setTitulo("Titulo3");
        dinamicoDTO.setDescripcion("Descripcion3");
        dinamicoDTO.setCategoria("Categoria3");
        dinamicoDTO.setLat(10.0);
        dinamicoDTO.setLon(10.0);
        dinamicoDTO.setFechaDelAcontecimiento(LocalDate.of(2025, 5, 28));
        dinamicoDTO.setFechaDeCarga(LocalDate.of(2025, 5, 28));

        List<HechoEstaticoInputDTO> estaticos = List.of(estaticoDTO);


        ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO();
        coleccionInputDTO.setTituloColeccion("TituloColeccion");
        coleccionInputDTO.setDescripcionColeccion("DescripcionColeccion");

        doReturn(desastres).when(hechoService).traerDesastres();
        doReturn(dinamicos).when(hechoService).traerHechosDinamicos();
        doReturn(estaticos).when(hechoService).traerHechosEstaticos();

        coleccionService.create(coleccionInputDTO);

        hechoService.actualizarHechos();

        Set<Origen> origenes = coleccionRepository.findAll().get(0).getHechos().stream().map(Hecho::getOrigen).collect(Collectors.toSet());

        assertEquals(3, origenes.size(), "Hay 3 origenes diferentes");
    }
}