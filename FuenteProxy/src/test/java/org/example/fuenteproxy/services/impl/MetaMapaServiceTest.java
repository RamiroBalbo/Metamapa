/*
package org.example.fuenteproxy.services.impl;
import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.services.ITransformadorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class MetaMapaServiceTest {
    @Autowired
    private MetaMapaService metaMapaService;

    @Autowired
    private ITransformadorService transformadorService;

    @Test
    void testGetHechosWithFilters() {
        List<HechoOutputDTO> hechos = metaMapaService
                .getHechosWithFilters(null, null, null, null, null)
                .block();

        assertNotNull(hechos);
        assertFalse(hechos.isEmpty());

        hechos.forEach(h -> System.out.println(h.getTitulo()));
    }
}

 */