package org.example.agregador;


import org.example.agregador.models.dtos.inputDTOs.ApiDesastreDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoDinamicoInputDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoEstaticoInputDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;


@SpringBootTest
@ExtendWith(MockitoExtension.class)
class AgregadorApplicationTests {

    public static class HechoDesastreController {
        private WebClient webClient;

        public void HechoDesastreCliente(WebClient webClient) {
            this.webClient = webClient;
        }

        public List<ApiDesastreDTO> getDesastres() {
            return webClient.get().uri("/api/desastres")
                    .retrieve()
                    .bodyToFlux(ApiDesastreDTO.class)
                    .collectList()
                    .block();
        }
    }

    public static class HechoEstaticoController {
        private WebClient webClient;

        public void HechoEstaticoCliente(WebClient webClient) {
            this.webClient = webClient;
        }

        public List<HechoEstaticoInputDTO> getEstaticos() {
            return webClient.get().uri("/api/fuenteEstatica/hechos")
                    .retrieve()
                    .bodyToFlux(HechoEstaticoInputDTO.class)
                    .collectList()
                    .block();
        }
    }

    public static class HechoDinamicoController {
        private WebClient webClient;

        public void HechoDinamicoCliente(WebClient webClient) {
            this.webClient = webClient;
        }

        public List<HechoDinamicoInputDTO> getDinamicos() {
            return webClient.get().uri("/api/fuenteEstatica/hechos")
                    .retrieve()
                    .bodyToFlux(HechoDinamicoInputDTO.class)
                    .collectList()
                    .block();
        }
    }



    @BeforeEach
    void setUp() {
        ApiDesastreDTO desastre = new ApiDesastreDTO();
        desastre.setTitulo("Inundacion");
        desastre.setDescripcion("Río desbordado");
        desastre.setCategoria("Desastre Natural");
        desastre.setLatitud(10.0);
        desastre.setLongitud(20.0);

        HechoDinamicoInputDTO dinamico = new HechoDinamicoInputDTO();
        dinamico.setId(UUID.randomUUID());
        dinamico.setTitulo("Incendio");
        dinamico.setDescripcion("Incendio forestal");
        dinamico.setCategoria("Fuego");
        dinamico.setLat(15.0);
        dinamico.setLon(25.0);
        dinamico.setFechaDelAcontecimiento(LocalDate.now());

        HechoEstaticoInputDTO estatico = new HechoEstaticoInputDTO();
        estatico.setTitulo("Corte de luz");
        estatico.setDescripcion("Apagon");
        estatico.setCategoria("Electricidad");
        estatico.setLat(5.0);
        estatico.setLon(35.0);


    }

    @Test
    @DisplayName("Si me entra 1 hecho de cada fuente, tengo tres hechos con origenes distintos en hechos")
    void hechosDistintos() {


    }
}
