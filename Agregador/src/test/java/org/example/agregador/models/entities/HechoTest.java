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
        ZonedDateTime fecha = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        Hecho hecho = new Hecho(
                personaMock,
                Origen.proxy,
                List.of("política", "internacional"),
                "Título",
                "Descripción",
                "Política",
                null,
                fecha
        );


        assertEquals(personaMock, hecho.getContribuyente());
        assertEquals(Origen.proxy, hecho.getOrigen());
        assertEquals(List.of("política", "internacional"), hecho.getEtiquetas());
        assertEquals("Título", hecho.getTitulo());
        assertEquals("Descripción", hecho.getDescripcion());
        assertEquals("Política", hecho.getCategoria().getNombre());
        assertEquals(fecha, hecho.getFechaDelAcontecimiento());
        assertFalse(hecho.getHechoDenunciado());
    }

    @Test
    void testSettersYGetters() {
        Hecho hecho = new Hecho();
        hecho.setTitulo("Un título");
        hecho.setDescripcion("Descripción");
        hecho.setOrigen(Origen.contribuyente);
        hecho.setHechoDenunciado(true);

        assertEquals("Un título", hecho.getTitulo());
        assertEquals("Descripción", hecho.getDescripcion());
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
                null,
                ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"))
        );

    }
}
