package org.example.agregador.services.impl;

import org.example.agregador.controllers.ColeccionController;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.FactoryFiltro;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.FiltroPorCategoria;
import org.example.agregador.models.entities.filtro.TipoFiltro;
import org.example.agregador.models.repositories.*;
import org.example.agregador.strategies.AlgoritmoAbsoluto;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class NavegacionTest {
    @MockBean
    private IColeccionesRepository coleccionRepository;

    @MockBean
    private ICambioDeEstadoRepository cambioDeEstadoRepository;

    @MockBean
    private ISolicitudRepository solicitudRepository;

    @MockBean
    private IContribuyenteRepository contribuyenteRepository;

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

    @Autowired
    private ColeccionService coleccionService;
    
    Coleccion coleccion;
    Hecho hecho1;
    Hecho hecho2;

    @BeforeEach
    public void setUp() {
        coleccion = new Coleccion("TituloColeccion", "DescripcionColeccion");
        Categoria catAgua = new Categoria("agua");

        hecho1 = new Hecho();
        hecho1.setTitulo("Hecho 1");
        hecho1.setDescripcion("Hecho consensuado");
        hecho1.setCategoria(catAgua);
        hecho1.setOrigen(Origen.contribuyente);
        hecho1.marcarConsenso(AlgoritmoDeConsenso.absoluta);
        hecho1.marcarConsenso(AlgoritmoDeConsenso.mayoriaSimple);
        hecho1.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones);

        hecho2 = new Hecho();
        hecho2.setTitulo("Hecho 2");
        hecho2.setDescripcion("Hecho no consensuado");
        hecho2.setOrigen(Origen.proxy);

        coleccion.getHechos().add(hecho1);
        coleccion.getHechos().add(hecho2);

        when(coleccionRepository.findById(any(UUID.class))).thenReturn(Optional.of(coleccion));
    }

    @Test
    @DisplayName("La navegacion irrestricta trae todos los hechos de una coleccion")
    void testNavegacionIrrestricta() {
        UUID coleccionId = UUID.randomUUID();
        List<HechoOutputDTO> outputs = coleccionService.navegacionIrrestricta(coleccionId);

        assertAll(
                () -> assertEquals(2, outputs.size(), "El output contiene todos los hechos de la coleccion"),
                () -> assertTrue(outputs.stream().anyMatch(h -> h.getDescripcion().equals("Hecho consensuado")),
                        "Contiene el hecho consensuado"),
                () -> assertTrue(outputs.stream().anyMatch(h -> h.getDescripcion().equals("Hecho no consensuado")),
                        "Contiene el hecho no consensuado")
        );
    }

    @Test
    @DisplayName("La navegacion filtrada con categoria ") 
    void testNavegacionFiltradaConCategoria() throws Exception {
        Categoria catAgua = new Categoria("agua");

        UUID coleccionId = UUID.randomUUID();

        FiltroPorCategoria filtroCategoria = new FiltroPorCategoria(catAgua);
        Filtro filtro = FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, filtroCategoria);

        assertNotNull(filtro);
        List<Filtro> filtros = List.of(filtro);

        List<HechoOutputDTO> outputs = coleccionService.navegacionFiltrada(coleccionId, filtros);

        assertEquals(1, outputs.size(), "El output solo contiene los hechos con categoria agua");


    }

    @Test
    @DisplayName("La navegacion consensuada solo trae los hechos consensuados de una coleccion")
    void testNavegacionConsensuada() {
        coleccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
        UUID coleccionId = UUID.randomUUID();
        ColeccionOutputDTO coleccion = coleccionService.findById(coleccionId);

        List<HechoOutputDTO> outputs = coleccionService.navegacionCurada(coleccionId);

        assertAll(
                () -> assertEquals(1, outputs.size(), "El output solo contiene los hechos consensuados"),
                () -> assertEquals("Hecho consensuado", outputs.get(0).getDescripcion(), "El hecho retornado es el consensuado"),
                () -> assertTrue(outputs.stream().noneMatch(h -> h.getDescripcion().equals("Hecho no consensuado")),
                        "No contiene el hecho no consensuado")
        );
    }

}