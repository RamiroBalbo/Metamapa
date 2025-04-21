package Entrega1.Escenario1;

import domain.datos.Hecho;
import domain.filtro.Filtro;
import domain.filtro.FiltroEntreFechas;
import domain.filtro.FiltroPorCategoria;
import domain.filtro.FiltroPorTitulo;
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
    @DisplayName("Filtrar hechos entre 01/01/2000 y 01/01/2010 debería dejar solo los tres primeros hechos")
    public void filtrarEntreFechas() {
        Filtro filtroEntreFechas = new FiltroEntreFechas(
                LocalDate.of(2000, 1, 1),
                LocalDate.of(2010, 1, 1)
        );

        visualizador.agregarFiltro(filtroEntreFechas);

        List<Hecho> hechosFiltrados = visualizador.obtenerHechosFiltrados(coleccion);

        List<String> titulosEsperados = List.of(
                "Caída de aeronave impacta en Olavarría",
                "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Caída de aeronave impacta en Venado Tuerto, Santa Fe"
        );

        List<String> titulosObtenidos = hechosFiltrados.stream()
                .map(Hecho::getTitulo)
                .toList();

        Assertions.assertTrue(titulosObtenidos.containsAll(titulosEsperados));
    }
}
