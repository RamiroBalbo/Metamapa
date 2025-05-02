package Entrega1.Escenario1;

import domain.datos.Hecho;
import domain.filtro.FiltrosUtils.Filtro;
import domain.filtro.filtroParaFechas.FiltroEntreFechas;
import domain.filtro.FiltrosUtils.FiltroPorCategoria;
import domain.filtro.FiltrosUtils.FiltroPorTitulo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.util.List;

public class TestEntrega1 extends SetUpEntrega1 {
    @org.junit.jupiter.api.Test
    @DisplayName("Un visualizador puede obtener la misma lista de hechos al visualizar sin filtros")
    public void ObtenerHechos() {


        List<Hecho> hechosVisualizados = visualizador.obtenerHechosFiltrados(coleccion);

        Assertions.assertEquals(hechosVisualizados, coleccion.getHechos());
    }



    @org.junit.jupiter.api.Test
    @DisplayName("Filtrar hechos entre 01/01/2000 y 01/01/2010 debería dejar solo los tres primeros hechos")
    public void filtrarEntreFechas() {
        Filtro filtroFechas = new FiltroEntreFechas(
                LocalDate.of(2000, 1, 1),
                LocalDate.of(2010, 1, 1)
        );

        coleccion.agregarCriterio(filtroFechas);

        coleccion.reloadCriterio();

        List<String> titulosEsperados = List.of(
                "Caída de aeronave impacta en Olavarría",
                "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Caída de aeronave impacta en Venado Tuerto, Santa Fe"
        );

        List<String> titulosObtenidos = coleccion.getHechos()
                .stream()
                .map(Hecho::getTitulo)
                .toList();

        Assertions.assertEquals(titulosEsperados, titulosObtenidos);
        //se agrega a la misma lista otro criterio en este caso por categoriia
        Filtro filtroCategoria = new FiltroPorCategoria("Caída de aeronave");
        coleccion.agregarCriterio(filtroCategoria);
        coleccion.reloadCriterio();
        List<String> titulosEsperadosNuevoCriterio = List.of(
                "Caída de aeronave impacta en Olavarría",
                "Caída de aeronave impacta en Venado Tuerto, Santa Fe"
        );
        List<String> titulosObtenidosNuevoCriterio= coleccion.getHechos()
                .stream()
                .map(Hecho::getTitulo)
                .toList();
        Assertions.assertEquals(titulosEsperadosNuevoCriterio, titulosObtenidosNuevoCriterio);

    }

    @org.junit.jupiter.api.Test
    @DisplayName("Si un visualizador filtra por categoría = “Caída de Aeronave” y título =”un título”, no encuentra nada")
    public void VisualizarConFiltro() {

        Filtro filtrotitulo = new FiltroPorTitulo("un título");
        Filtro filtrocat = new FiltroPorCategoria("Caída de Aeronave");

        visualizador.agregarFiltro(filtrocat);
        visualizador.agregarFiltro(filtrotitulo);

        List<Hecho> hechosVisualizados = visualizador.obtenerHechosFiltrados(coleccion);

        Assertions.assertEquals(hechosVisualizados.size(), 0);
    }

    @org.junit.jupiter.api.Test
    @DisplayName("Etiquetar al hecho 'Caída de aeronave impacta en Olavarría' con 'Olavarría' y 'Grave'")
    public void etiquetarHechoConDosEtiquetas() {

        Hecho hecho = coleccion.getHechos().stream()
                .filter(h -> h.getTitulo().equals("Caída de aeronave impacta en Olavarría"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Hecho no encontrado"));

        hecho.getEtiquetas().add("Olavarría");
        hecho.getEtiquetas().add("Grave");

        List<String> etiquetas = hecho.getEtiquetas();
        Assertions.assertTrue(etiquetas.contains("Olavarría"), "Debe contener la etiqueta 'Olavarría'");
        Assertions.assertTrue(etiquetas.contains("Grave"), "Debe contener la etiqueta 'Grave'");
    }
}
