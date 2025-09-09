
package org.example.fuenteproxy.services.impl;
import org.example.fuenteproxy.models.entities.Hecho;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT) // Revisar
class MetaMapaServiceTest {

    @TestConfiguration
    static class WebClientTestConfig {
        @Bean
        public WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }
    }

    private MetaMapaService metaMapaService;

    @BeforeEach
    void setup() {
        metaMapaService = Mockito.mock(MetaMapaService.class);
    }

    @Test
    void testGetHechosWithFilters() {

        Hecho hecho = new Hecho(null,"Titulo", "Descripccion", "Categoria",
                10.0,10.0, ZonedDateTime.now(ZoneId.of("UTC")));

        List<Hecho> desastres = List.of(hecho);

        doReturn(desastres).when(metaMapaService).getHechosWithFilters
                (null, null, null, null, null);

        List<Hecho> hechos = metaMapaService.getHechosWithFilters
                (null, null, null, null, null);

        assertNotNull(hechos);

    }
}

