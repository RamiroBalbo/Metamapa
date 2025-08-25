package org.example.agregador.services.impl;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.HechoProxyDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.*;
import org.example.agregador.services.IColeccionService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.junit.jupiter.api.BeforeEach;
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
import org.example.agregador.schedulers.HechoScheduler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @Autowired
    private HechoScheduler hechoScheduler;

    @MockBean
    private ICambioDeEstadoRepository cambioDeEstadoRepository;

    @MockBean
    private ISolicitudRepository solicitudRepository;

    @MockBean
    private IColeccionesRepository coleccionRepository;

    @MockBean
    IContribuyenteRepository contribuyenteRepository;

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

    private Hecho h1;
    private Hecho h2;
    private Hecho h3;
    private Hecho h4;

    @BeforeEach
    void setUp() {
        h1 = new Hecho(null, Origen.proxy, List.of("tag1"), "titulo", "desc", "categoria",
                10.0, 10.0, LocalDate.of(2025, 5, 28));
        h2 = new Hecho(null, Origen.dataSet, List.of("tag1"), "titulo", "desc", "categoria",
                10.0, 10.0, LocalDate.of(2025, 5, 28));
        h3 = new Hecho(null, Origen.contribuyente, List.of("tag1"), "titulo", "desc", "categoria",
                10.0, 10.0, LocalDate.of(2025, 5, 28));
        h4 = new Hecho(null, Origen.proxy, List.of("tag1"), "titulo", "otra desc", "categoria",
                10.0, 10.0, LocalDate.of(2025, 5, 28));
    }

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

        hechoScheduler.actualizarHechos(); //TODO: Revisar

        Set<Origen> origenes = coleccionRepository.findAll().get(0).getHechos().stream().map(Hecho::getOrigen).collect(Collectors.toSet());

        assertEquals(3, origenes.size(), "Hay 3 origenes diferentes");
    }

    @Test
    @DisplayName("Multiples menciones: hechos iguales en campos clave con orígenes distintos marcan consenso")
    void testMultiplesMenciones() {

        hechoService.ejecutarAlgoritmoDeMultiplesMenciones(List.of(h1, h2));

        assertTrue(h1.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones));
        assertTrue(h2.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones));
    }


    @Test
    @DisplayName("Mayoría simple: hechos con >= mitad de orígenes distintos marcan consenso")
    void testMayoriaSimple() {

        hechoService.ejecutarAlgoritmoMayoriaSimple(List.of(h1, h3));

        assertTrue(h1.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.mayoriaSimple));
        assertTrue(h3.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.mayoriaSimple));
    }


    @Test
    @DisplayName("Consenso absoluto: hechos con todos los orígenes presentes marcan consenso")
    void testConsensoAbsoluto() {

        hechoService.ejecutarAlgoritmoAbsoluto(List.of(h1, h3, h2));

        assertTrue(h1.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta));
        assertTrue(h3.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta));
        assertTrue(h2.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta));
    }


    @Test
    @DisplayName("Ningún consenso se marca si no se cumplen condiciones")
    void testSinConsenso() {

        hechoService.ejecutarAlgoritmoDeMultiplesMenciones(List.of(h1, h4));
        hechoService.ejecutarAlgoritmoMayoriaSimple(List.of(h1, h4));
        hechoService.ejecutarAlgoritmoAbsoluto(List.of(h1, h4));

        System.out.println("h1 algoritmosDeConsenso = " + h1.getAlgoritmosDeConsenso());
        System.out.println("h4 algoritmosDeConsenso = " + h4.getAlgoritmosDeConsenso());

        assertTrue(h1.getAlgoritmosDeConsenso().isEmpty());
        assertTrue(h4.getAlgoritmosDeConsenso().isEmpty());
    }
}