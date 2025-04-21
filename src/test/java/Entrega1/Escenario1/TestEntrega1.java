package Entrega1.Escenario1;

import domain.datos.Hecho;
import domain.filtro.Filtro;
import domain.filtro.FiltroPorCategoria;
import domain.filtro.FiltroPorTitulo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;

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

}
