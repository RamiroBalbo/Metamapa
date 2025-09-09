package org.example.agregador.models.entities;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Personas.Persona;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HechoTest {

    private Persona personaMock;

    @BeforeEach
    void setUp() {
        personaMock = Mockito.mock(Persona.class);
    }

    @Test
    void testMarcarConsenso_agregaAlgoritmo() {
        Hecho hecho = hechoBase();
        hecho.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones);

        assertTrue(hecho.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones));
    }

    @Test
    void testMarcarConsenso_noAgregaDuplicados() {
        Hecho hecho = hechoBase();
        hecho.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones);
        hecho.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones);

        assertEquals(1, hecho.getAlgoritmosDeConsenso().size());
    }

    @Test
    void testEsValidoModificarlo_trueCuandoEstaDentroDe7Dias() {
        Hecho hecho = hechoBase();
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")).minusDays(3));

        assertTrue(hecho.esValidoModificarlo());
    }

    @Test
    void testEsValidoModificarlo_falseCuandoPasanMasDe7Dias() {
        Hecho hecho = hechoBase();
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")).minusDays(8));

        assertFalse(hecho.esValidoModificarlo());
    }

    @Test
    void testEqualsYHashCode_igualesSiMismosDatos() {
        Hecho hecho1 = hechoBase();
        Hecho hecho2 = hechoBase();

        assertEquals(hecho1, hecho2);
        assertEquals(hecho1.hashCode(), hecho2.hashCode());
    }

    @Test
    void testEquals_diferenteSiCambiaTitulo() {
        Hecho hecho1 = hechoBase();
        Hecho hecho2 = hechoBase();
        hecho2.setTitulo("Otro título");

        assertNotEquals(hecho1, hecho2);
    }

    @Test
    void testConstructorValoresSeteadosCorrectamente() {
        ZonedDateTime fecha = ZonedDateTime.of(2023, 1, 1);
        Hecho hecho = new Hecho(
                personaMock,
                Origen.proxy,
                List.of("política", "internacional"),
                "Título",
                "Descripción",
                "Política",
                -34.6037,
                -58.3816,
                fecha
        );

        assertEquals(personaMock, hecho.getContribuyente());
        assertEquals(Origen.proxy, hecho.getOrigen());
        assertEquals(List.of("política", "internacional"), hecho.getEtiquetas());
        assertEquals("Título", hecho.getTitulo());
        assertEquals("Descripción", hecho.getDescripcion());
        assertEquals("Política", hecho.getCategoria());
        assertEquals(-34.6037, hecho.getLat());
        assertEquals(-58.3816, hecho.getLon());
        assertEquals(fecha, hecho.getFechaDelAcontecimiento());
        assertEquals(ZonedDateTime.now(ZoneId.of("UTC")), hecho.getFechaDeCarga());
        assertFalse(hecho.getHechoDenunciado());
    }

    @Test
    void testSettersYGetters() {
        Hecho hecho = new Hecho();
        hecho.setTitulo("Un título");
        hecho.setDescripcion("Descripción");
        hecho.setLat(1.23);
        hecho.setLon(4.56);
        hecho.setOrigen(Origen.contribuyente);
        hecho.setHechoDenunciado(true);

        assertEquals("Un título", hecho.getTitulo());
        assertEquals("Descripción", hecho.getDescripcion());
        assertEquals(1.23, hecho.getLat());
        assertEquals(4.56, hecho.getLon());
        assertEquals(Origen.contribuyente, hecho.getOrigen());
        assertTrue(hecho.getHechoDenunciado());
    }

    private Hecho hechoBase() {
        return new Hecho(
                personaMock,
                Origen.dataSet,
                List.of("etiqueta1", "etiqueta2"),
                "Titulo de prueba",
                "Descripcion de prueba",
                "Categoria",
                12.34,
                56.78,
                ZonedDateTime.of(2023, 1, 1)
        );
    }
}
