package org.example.agregador.services.impl;

import org.example.agregador.controllers.ColeccionController;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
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
    
    @Autowired
    private ColeccionController coleccionController;
    
    private Coleccion coleccion;
    
    @BeforeEach
    public void setUp() {
        coleccion = new Coleccion("TituloColeccion", "DescripcionColeccion");
        
        Hecho hecho1 = new Hecho();
        hecho1.setDescripcion("Hecho consensuado");
        hecho1.marcarConsenso(AlgoritmoDeConsenso.absoluta);
        hecho1.marcarConsenso(AlgoritmoDeConsenso.mayoriaSimple);
        hecho1.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones);
        
        Hecho hecho2 = new Hecho();
        hecho2.setDescripcion("Hecho no consensuado");
        
        coleccion.getHechos().add(hecho1);
        coleccion.getHechos().add(hecho2);
        
        when(coleccionRepository.findById(any(UUID.class))).thenReturn(Optional.of(coleccion));
    }
    
    @Test
    @DisplayName("La navegacion irrestricta trae todos los hechos de una coleccion")
    void testNavegacionIrrestricta() {
        UUID coleccionId = UUID.randomUUID();
        List<HechoOutputDTO> outputs = coleccionController.navegacionIrrestricta(coleccionId);
        
        assertAll(
            () -> assertEquals(2, outputs.size(), "El output contiene todos los hechos de la coleccion"),
            () -> assertTrue(outputs.stream().anyMatch(h -> h.getDescripcion().equals("Hecho consensuado")),
                    "Contiene el hecho consensuado"),
            () -> assertTrue(outputs.stream().anyMatch(h -> h.getDescripcion().equals("Hecho no consensuado")),
                    "Contiene el hecho no consensuado")
        );
    }
}