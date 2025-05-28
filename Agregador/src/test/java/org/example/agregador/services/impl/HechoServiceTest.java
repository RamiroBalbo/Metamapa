package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.impl.ColeccionesRepository;
import org.example.agregador.services.IColeccionService;
import org.example.fuentedinamica.controllers.HechoController;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@SpringJUnitConfig(HechoService.class)
@WebFluxTest(HechoService.class)
class HechoServiceTest {

    @Autowired
    private HechoService hechoService;

    @Mock
    private IColeccionService coleccionService;


    @Test
    void ActualizarHechosTest() throws Exception {
        org.example.fuenteproxy.models.dtos.output.HechoOutputDTO desastreDTO = new org.example.fuenteproxy.models.dtos.output.HechoOutputDTO();
        desastreDTO.setTitulo("Titulo1");
        desastreDTO.setDescripcion("Descripcion1");
        desastreDTO.setCategoria("Categoria1");
        desastreDTO.setLatitud(10.0);
        desastreDTO.setLongitud(10.0);
        desastreDTO.setFecha_hecho(LocalDate.of(2025, 5, 28));

        List<org.example.fuenteproxy.models.dtos.output.HechoOutputDTO> desastres = List.of(desastreDTO);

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

        org.example.fuenteestatica.models.dtos.output.HechoOutputDTO estaticoDTO = new org.example.fuenteestatica.models.dtos.output.HechoOutputDTO();
        estaticoDTO.setTitulo("Titulo3");
        estaticoDTO.setDescripcion("Descripcion3");
        estaticoDTO.setCategoria("Categoria3");
        estaticoDTO.setLat(10.0);
        estaticoDTO.setLon(10.0);
        estaticoDTO.setFecha(LocalDate.of(2025, 5, 28));

        List<org.example.fuenteestatica.models.dtos.output.HechoOutputDTO> estaticos = List.of(estaticoDTO);


        ColeccionInputDTO coleccionInputDTO = new ColeccionInputDTO();
        coleccionInputDTO.setTituloColeccion("TituloColeccion");
        coleccionInputDTO.setDescripcionColeccion("DescripcionColeccion");

        HechoController hechoDinamicoController = mock(HechoController.class);
        when(hechoDinamicoController.getAllHechos()).thenReturn(dinamicos);

        coleccionService.create(coleccionInputDTO);

        hechoService.actualizarHechos();

    }
}