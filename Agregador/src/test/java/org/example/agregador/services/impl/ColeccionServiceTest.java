package org.example.agregador.services.impl;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.*;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ColeccionServiceTest {

    @InjectMocks
    private ColeccionService coleccionService;

    @Mock
    private ICambioDeEstadoRepository cambioDeEstadoRepository;

    @Mock
    private ISolicitudRepository solicitudRepository;

    @Mock
    private IColeccionesRepository coleccionRepository;

    @Mock
    IContribuyenteRepository contribuyenteRepository;
    @Mock
    private IHechoRepository hechoRepository;

    @Mock
    private ModelMapper modelMapper;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testFindById_devuelveDTO() {
        UUID id = UUID.randomUUID();
        Coleccion coleccion = new Coleccion("Título", "Desc");
        ColeccionOutputDTO dtoMock = new ColeccionOutputDTO();
        dtoMock.setTituloColeccion("Título");

        when(coleccionRepository.findById(id)).thenReturn(Optional.of(coleccion));
        when(modelMapper.map(coleccion, ColeccionOutputDTO.class)).thenReturn(dtoMock);

        ColeccionOutputDTO result = coleccionService.findById(id);

        assertEquals("Título", result.getTituloColeccion());
    }

    @Test
    void testCreate_guardaColeccionYDevuelveDTO() {
        ColeccionInputDTO inputDTO = new ColeccionInputDTO();
        inputDTO.setTituloColeccion("Colección de Prueba");
        inputDTO.setDescripcionColeccion("Descripción");

        List<Hecho> hechosMock = List.of(mock(Hecho.class), mock(Hecho.class));

        Coleccion coleccion = new Coleccion("Colección de Prueba", "Descripción");
        coleccion.setHechos(hechosMock);

        ColeccionOutputDTO outputEsperadoDTO = new ColeccionOutputDTO();
        outputEsperadoDTO.setTituloColeccion("Colección de Prueba");
        outputEsperadoDTO.setDescripcionColeccion("Descripción");
        //no considere necesario setear los hechos

        when(hechoRepository.findAll()).thenReturn(hechosMock);
        when(modelMapper.map(any(Coleccion.class), eq(ColeccionOutputDTO.class))).thenReturn(outputEsperadoDTO);

        ColeccionOutputDTO outputDTO = coleccionService.create(inputDTO);

        assertEquals("Colección de Prueba", outputDTO.getTituloColeccion());
    }

    @Test
    void testFindById_retornaDTO_siExiste() {
        UUID id = UUID.randomUUID();
        Coleccion coleccion = new Coleccion("Título", "Descripción");
        coleccion.setId(id);
        ColeccionOutputDTO DtoEsperado = new ColeccionOutputDTO();
        DtoEsperado.setTituloColeccion("Título");

        when(coleccionRepository.findById(id)).thenReturn(Optional.of(coleccion));
        when(modelMapper.map(coleccion, ColeccionOutputDTO.class)).thenReturn(DtoEsperado);

        ColeccionOutputDTO dto = coleccionService.findById(id);

        assertEquals("Título", dto.getTituloColeccion());
    }

    @Test
    void testFindById_lanzaNotFoundException_siNoExiste() {
        UUID id = UUID.randomUUID();
        when(coleccionRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> coleccionService.findById(id));
    }

    @Test
    void testGetAllHechosFromColeccion_devuelveHechosMapeados() {
        UUID id = UUID.randomUUID();
        Hecho hecho1 = mock(Hecho.class);
        Hecho hecho2 = mock(Hecho.class);
        Coleccion coleccion = new Coleccion("Título", "Desc");
        coleccion.setHechos(List.of(hecho1, hecho2));

        when(coleccionRepository.findById(id)).thenReturn(Optional.of(coleccion));

        List<HechoOutputDTO> resultado = coleccionService.getAllHechosFromColeccion(id);

        assertEquals(2, resultado.size());
    }

    @Test
    void testDeleteColeccionById_invocaDelete() {
        UUID id = UUID.randomUUID();

        coleccionService.deleteColeccionById(id);

        verify(coleccionRepository, times(1)).deleteById(id);
    }

    @Test
    void testUpdate_modificaTituloYDescripcion() {
        UUID id = UUID.randomUUID();
        Coleccion coleccion = new Coleccion("Viejo Título", "Vieja Descripción");

        when(coleccionRepository.findById(id)).thenReturn(Optional.of(coleccion));

        coleccionService.update(id, "Nuevo Título", "Nueva Descripción");

        assertEquals("Nuevo Título", coleccion.getTitulo());
        assertEquals("Nueva Descripción", coleccion.getDescripcion());
        verify(coleccionRepository).save(coleccion);
    }

    @Test
    void testModificarAlgoritmoDeConsenso_modificaAlgoritmo() {
        UUID id = UUID.randomUUID();
        Coleccion coleccion = new Coleccion("Título", "Desc");

        when(coleccionRepository.findById(id)).thenReturn(Optional.of(coleccion));

        coleccionService.modificarAlgoritmoDeConsenso(id, AlgoritmoDeConsenso.multiplesMenciones);

        assertEquals(AlgoritmoDeConsenso.multiplesMenciones, coleccion.getAlgoritmoAsociado());
    }
}
