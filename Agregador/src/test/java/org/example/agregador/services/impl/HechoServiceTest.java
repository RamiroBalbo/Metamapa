package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.HechoProxyDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
@Import(ModelMapperConfig.class)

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

    @MockBean
    private IColeccionesRepository coleccionRepository;

    @Autowired
    private ImportadorDeFuentes importadorDeFuentes;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private HechoService hechoService;

    @MockBean
    private IHechoRepository hechoRepository;


    @SpyBean
    private ImportadorDeFuentes importadorDeFuentesSpy;

    @Test
    @DisplayName("Si cada fuente da 1 hecho, la coleccion tendra hechos con distintos origenes")
    void ActualizarHechosTest() throws Exception {
        HechoProxyDTO desastreDTO = new HechoProxyDTO();
        desastreDTO.setTitulo("Titulo1");
        desastreDTO.setDescripcion("Descripcion1");
        desastreDTO.setCategoria("Categoria1");
        desastreDTO.setLatitud(10.0);
        desastreDTO.setLongitud(10.0);
        desastreDTO.setFecha_hecho(LocalDate.of(2025, 5, 28));
        Hecho hechoProxy = modelMapper.map(desastreDTO, Hecho.class);
        hechoProxy.setOrigen(Origen.proxy);
        List<Hecho> desastres = List.of(hechoProxy);

        HechoDinamicoInputDTO dinamicoDTO = new HechoDinamicoInputDTO();
        dinamicoDTO.setId(UUID.randomUUID());
        dinamicoDTO.setTitulo("Titulo2");dinamicoDTO.setDescripcion("Descripcion2");
        dinamicoDTO.setCategoria("Categoria2");
        dinamicoDTO.setLat(10.0);
        dinamicoDTO.setLon(10.0);
        dinamicoDTO.setFechaDelAcontecimiento(LocalDate.of(2025, 5, 28));
        dinamicoDTO.setFechaDeCarga(LocalDate.of(2025, 5, 28));
        Hecho hechoDinamico = modelMapper.map(dinamicoDTO, Hecho.class);
        hechoDinamico.setOrigen(Origen.dataSet);
        List<Hecho> dinamicos = List.of(hechoDinamico);

        HechoEstaticoInputDTO estaticoDTO = new HechoEstaticoInputDTO();
        estaticoDTO.setTitulo("Titulo3");
        estaticoDTO.setDescripcion("Descripcion3");
        estaticoDTO.setCategoria("Categoria3");
        estaticoDTO.setLat(10.0);
        estaticoDTO.setLon(10.0);
        estaticoDTO.setFecha(LocalDate.of(2025, 5, 28));
        Hecho hechoEstatico = modelMapper.map(estaticoDTO, Hecho.class);
        hechoEstatico.setOrigen(Origen.contribuyente);
        List<Hecho> estaticos = List.of(hechoEstatico);

        List<Hecho> hechosLista = new ArrayList<>();
        hechosLista.addAll(desastres);
        hechosLista.addAll(dinamicos);
        hechosLista.addAll(estaticos);


        ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO();
        coleccionInputDTO.setTituloColeccion("TituloColeccion");
        coleccionInputDTO.setDescripcionColeccion("DescripcionColeccion");

        doReturn(hechosLista).when(importadorDeFuentes).traerHechosDeFuentes();

        when(hechoRepository.findAll()).thenReturn(hechosLista);

        when(coleccionRepository.save(any(Coleccion.class))).thenAnswer(invocation -> {
            Coleccion col = invocation.getArgument(0);
            if (col.getId() == null) {
                col.setId(UUID.randomUUID()); // Simulate ID generation
            }
            return col;
        });


        when(coleccionRepository.findAll()).thenAnswer(invocation -> {
            Coleccion col = new Coleccion("TituloColeccion", "DescripcionColeccion");
            col.setHechos(hechosLista);
            return List.of(col);
        });


        coleccionService.create(coleccionInputDTO);

        hechoService.actualizarHechos();

        Set<Origen> origenes = coleccionRepository.findAll().get(0).getHechos().stream().map(Hecho::getOrigen).collect(Collectors.toSet());

        assertEquals(3, origenes.size(), "Hay 3 origenes diferentes");
    }
}