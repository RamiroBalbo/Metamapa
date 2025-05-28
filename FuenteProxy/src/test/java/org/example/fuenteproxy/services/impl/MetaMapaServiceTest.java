
package org.example.fuenteproxy.services.impl;
import domain.datos.Hecho;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.ITransformadorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class MetaMapaServiceTest {

    @TestConfiguration
    static class WebClientTestConfig {
        @Bean
        public WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }
    }

    @SpyBean
    private MetaMapaService metaMapaService;


    @Test
    void testGetHechosWithFilters() {

        HechoOutputDTO hecho = new HechoOutputDTO("Titulo", "Descripccion", "Categoria",
                10.0,10.0, LocalDate.now());

        Mono<List<HechoOutputDTO>> desastres = Mono.just(List.of(hecho));

        doReturn(desastres).when(metaMapaService).getHechosWithFilters
                (null, null, null, null, null);

        List<HechoOutputDTO> hechos = metaMapaService.getHechosWithFilters
                (null, null, null, null, null).block();

        assertNotNull(hechos);

    }
}

