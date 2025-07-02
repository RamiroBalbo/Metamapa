package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Persona;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.entities.spam.DetectorSpam;
import org.example.agregador.models.repositories.IContribuyenteRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
class SolicitudServiceTest {

    @Mock
    private ISolicitudRepository solicitudRepository;

    @Mock
    private IContribuyenteRepository contribuyenteRepository;

    @Mock
    private IHechoRepository hechoRepository;

    @InjectMocks
    private SolicitudService solicitudService;

    public SolicitudServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @BeforeEach
    public void SetUp() {
        DetectorSpam.init();
    }

    @Test
    @DisplayName("Validar que una solicitud que se intenta cargar es spam")
    void testCargarDenunciaSpam() {
        SolicitudInputDTO solicitudDTO = new SolicitudInputDTO();
        UUID idHechoUUID = UUID.randomUUID();
        UUID idContribuyente = UUID.randomUUID();

        solicitudDTO.setHechoId(idHechoUUID);
        solicitudDTO.setContribuyenteId(idContribuyente);
        solicitudDTO.setDescripcion("No se");

        Hecho hecho = new Hecho();
        Persona persona = new Persona();


        when(hechoRepository.findById(idHechoUUID)).thenReturn(Optional.of(hecho));
        when(contribuyenteRepository.findById(idContribuyente)).thenReturn(Optional.of(persona));


        Exception exception = assertThrows(Exception.class, () -> {
            solicitudService.cargarDenuncia(solicitudDTO);
        });

        assertEquals("La solicitud ha sido detectada como spam", exception.getMessage());
        verify(solicitudRepository, never()).save(any(Solicitud.class));
    }
    @Test
    @DisplayName("Validar que una solicitud que se intenta cargar no es spam")
    void testCargarDenunciaNoSpam() {
        SolicitudInputDTO solicitudDTO = new SolicitudInputDTO();
        UUID idHechoUUID = UUID.randomUUID();
        UUID idContribuyente = UUID.randomUUID();

        solicitudDTO.setHechoId(idHechoUUID);
        solicitudDTO.setContribuyenteId(idContribuyente);
        solicitudDTO.setDescripcion("El agua del arroyo huele mal");

        Hecho hecho = new Hecho();
        Persona persona = new Persona();

        when(hechoRepository.findById(idHechoUUID)).thenReturn(Optional.of(hecho));
        when(contribuyenteRepository.findById(idContribuyente)).thenReturn(Optional.of(persona));

        try {
            solicitudService.cargarDenuncia(solicitudDTO);
            verify(solicitudRepository).save(any(Solicitud.class));
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }



}