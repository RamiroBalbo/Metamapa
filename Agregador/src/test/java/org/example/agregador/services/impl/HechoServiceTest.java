package org.example.agregador.services.impl;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.HechoProxyDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.ubicacion.Provincia;
import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.example.agregador.models.repositories.*;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.strategies.AlgoritmoAbsoluto;
import org.example.agregador.strategies.AlgoritmoMayoriaSimple;
import org.example.agregador.strategies.AlgoritmoMultiplesMenciones;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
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
import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.*;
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
    private IContribuyenteRepository contribuyenteRepository;

    @Autowired
    private ImportadorDeFuentes importadorDeFuentes;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private HechoService hechoService;

    @MockBean
    private IHechoRepository hechoRepository;

    @MockBean
    private IUbicacionRepository ubicacionRepository;

    @MockBean
    private IProvinciaRepository provinciaRepository;

    @MockBean
    private ICategoriaRepository categoriaRepository;

    @MockBean
    private IMultimediaRepository multimediaRepository;

    @MockBean
    private ICiudadRepository ciudadRepository;


    @SpyBean
    private ImportadorDeFuentes importadorDeFuentesSpy;

    private Hecho h1;
    private Hecho h2;
    private Hecho h3;
    private Hecho h4;

    @BeforeEach
    void setUp() {
        Ubicacion ubicacion = new Ubicacion();

        h1 = new Hecho(
                null, // Contribuyente
                Origen.proxy,
                List.of("tag1"), // Etiquetas
                "titulo", // Titulo
                "desc", // Descripción
                "categoria", // Categoria
                ubicacion, // Ubicación object
                ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")) // Fecha del acontecimiento
        );

        h2 = new Hecho(
                null, // Contribuyente
                Origen.dataSet,
                List.of("tag1"), // Etiquetas
                "titulo", // Título
                "desc", // Descripción
                "categoria", // Categoria
                ubicacion, // Ubicación object
                ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")) // Fecha del acontecimiento
        );

        h3 = new Hecho(
                null, // Contribuyente
                Origen.contribuyente,
                List.of("tag1"), // Etiquetas
                "titulo", // Título
                "desc", // Descripción
                "categoria", // Categoria
                ubicacion, // Ubicación object
                ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")) // Fecha del acontecimiento
        );

        h4 = new Hecho(
                null, // Contribuyente
                Origen.proxy,
                List.of("tag1"), // Etiquetas
                "titulo", // Título
                "otra desc", // Diferente Descripción
                "categoria", // Categoria
                ubicacion, // Ubicación object
                ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")) // Fecha del acontecimiento
        );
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
        desastreDTO.setFecha_hecho(ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")));
        Hecho hechoProxy = modelMapper.map(desastreDTO, Hecho.class);
        hechoProxy.setOrigen(Origen.proxy);
        List<Hecho> desastres = List.of(hechoProxy);

        HechoDinamicoInputDTO dinamicoDTO = new HechoDinamicoInputDTO();
        dinamicoDTO.setId(UUID.randomUUID());
        dinamicoDTO.setTitulo("Titulo2");dinamicoDTO.setDescripcion("Descripcion2");
        dinamicoDTO.setCategoria("Categoria2");
        dinamicoDTO.setFechaDelAcontecimiento(ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")));
        dinamicoDTO.setFechaDeCarga(ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")));
        Hecho hechoDinamico = modelMapper.map(dinamicoDTO, Hecho.class);
        hechoDinamico.setOrigen(Origen.dataSet);
        List<Hecho> dinamicos = List.of(hechoDinamico);

        HechoEstaticoInputDTO estaticoDTO = new HechoEstaticoInputDTO();
        estaticoDTO.setTitulo("Titulo3");
        estaticoDTO.setDescripcion("Descripcion3");
        estaticoDTO.setCategoria("Categoria3");
        estaticoDTO.setFecha(ZonedDateTime.of(2025, 5, 28, 0, 0, 0, 0, ZoneId.of("UTC")));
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
        Coleccion unaColeccion=new Coleccion("ok","Para test");
        unaColeccion.setUnAlgoritmo(new AlgoritmoMultiplesMenciones());
        List<Hecho> listaHechos = new ArrayList<>();
        listaHechos.add(h1);
        listaHechos.add(h2);
        unaColeccion.setHechos(listaHechos);

        unaColeccion.actuarSegunAlgoritmo();

        assertTrue(unaColeccion.getHechos().get(0).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones));
        assertTrue(unaColeccion.getHechos().get(1).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones));
    }


    @Test
    @DisplayName("Mayoría simple: hechos con >= mitad de orígenes distintos marcan consenso")
    void testMayoriaSimple() {
        Coleccion unaColeccion=new Coleccion("ok","Para test");
        unaColeccion.setUnAlgoritmo(new AlgoritmoMayoriaSimple());
        List<Hecho> listaHechos = new ArrayList<>();
        listaHechos.add(h1);
        listaHechos.add(h3);
        unaColeccion.setHechos(listaHechos);

        unaColeccion.actuarSegunAlgoritmo();

        assertTrue(unaColeccion.getHechos().get(0).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.mayoriaSimple));
        assertTrue(unaColeccion.getHechos().get(1).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.mayoriaSimple));
    }


    @Test
    @DisplayName("Consenso absoluto: hechos con todos los orígenes presentes marcan consenso")
    void testConsensoAbsoluto() {


        Coleccion unaColeccion=new Coleccion("ok","Para test");
        unaColeccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
        List<Hecho> listaHechos = new ArrayList<>();
        listaHechos.add(h1);
        listaHechos.add(h2);
        listaHechos.add(h3);
        unaColeccion.setHechos(listaHechos);

        unaColeccion.actuarSegunAlgoritmo();

        assertTrue(unaColeccion.getHechos().get(0).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta)); //TODO: se puede ver el hecho en particular tambien, cambiarlo a eso
        assertTrue(unaColeccion.getHechos().get(1).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta));
        assertTrue(unaColeccion.getHechos().get(2).getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta));
    }

    @Test
    @DisplayName("Ningún consenso se marca si no se cumplen condiciones")
    void testSinConsenso() {
        Coleccion unaColeccion = new Coleccion("ok", "Para test");

        unaColeccion.setUnAlgoritmo(new AlgoritmoMultiplesMenciones());
        unaColeccion.setHechos(List.of(h1,h4));
        unaColeccion.actuarSegunAlgoritmo();

        unaColeccion.setUnAlgoritmo(new AlgoritmoMayoriaSimple());
        unaColeccion.actuarSegunAlgoritmo();

        unaColeccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
        unaColeccion.actuarSegunAlgoritmo();

        assertTrue(h1.getAlgoritmosDeConsenso().isEmpty());
        assertTrue(h4.getAlgoritmosDeConsenso().isEmpty());
    }
}
