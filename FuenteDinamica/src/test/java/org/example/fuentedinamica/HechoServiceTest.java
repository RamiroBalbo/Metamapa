package org.example.fuentedinamica;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Personas.Contribuyente;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.services.impl.HechoService;
import org.example.fuentedinamica.services.impl.MultimediaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HechoServiceTest {
    @Mock
    private IHechoRepository hechoRepository;

    @Mock
    private IContribuyenteRepository contribuyenteRepository;

    @Mock
    private IMultimediaRepository multimediaRepository;

    @Mock
    private MultimediaService multimediaService;

    @InjectMocks
    private HechoService hechoService;


    @Test
    @DisplayName("Creación de un hecho a partir de una fuente dinámica, sin multimedia")
    public void createHecho() {
        UUID id = UUID.randomUUID();
        Contribuyente mockContribuyente = new Contribuyente();
        mockContribuyente.setId(id);
        mockContribuyente.setNombre("Ramiro");
        mockContribuyente.setApellido("Balbo");
        
        when(contribuyenteRepository.findById(any(UUID.class))).thenReturn(mockContribuyente);
        when(hechoRepository.findByTitulo(anyString())).thenReturn(null);
        when(hechoRepository.save(any(Hecho.class))).thenAnswer(invocation -> {
            Hecho hechoToSave = invocation.getArgument(0);
            hechoToSave.setId(UUID.randomUUID());
            return hechoToSave;
        });
        
        HechoInputDTO inputDTO = new HechoInputDTO();
        inputDTO.setTitulo("Quema de arboles en el Amazona");
        inputDTO.setDescripcion("Se perdieron 5000 hectáreas");
        inputDTO.setCategoria("Incendio");
        LocalDate fechaAcontecimiento = LocalDate.of(2024, 6, 21);
        inputDTO.setFechaDelAcontecimiento(fechaAcontecimiento);
        inputDTO.setLat(5.0);
        inputDTO.setLon(5.0);
        inputDTO.setIdContribuyente(id);

        HechoOutputDTO output = null;
        try {
             output = hechoService.create(inputDTO);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        
        ArgumentCaptor<Hecho> captor = ArgumentCaptor.forClass(Hecho.class);
        verify(hechoRepository).save(captor.capture());
        Hecho saved = captor.getValue();
        
        assertEquals("Quema de arboles en el Amazona", saved.getTitulo());
        assertEquals("Se perdieron 5000 hectáreas", saved.getDescripcion());
        assertEquals("Incendio", saved.getCategoria());
        assertEquals(5.0, saved.getLat());
        assertEquals(5.0, saved.getLon());
        assertEquals(fechaAcontecimiento, saved.getFechaDelAcontecimiento());
        assertEquals(LocalDate.now(), saved.getFechaDeCarga());
        assertFalse(saved.getConsultado());
        assertSame(mockContribuyente, saved.getContribuyente());
        assertNull(saved.getMultimedia());

        assertNotNull(output);
        assertNotNull(output.getId());
        assertEquals(saved.getId(), output.getId());
        assertEquals("Quema de arboles en el Amazona", output.getTitulo());
    }
}