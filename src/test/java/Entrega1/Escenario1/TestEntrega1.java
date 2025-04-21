package Entrega1.Escenario1;

import domain.datos.Hecho;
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
    @DisplayName("")
    public void VisualizarConFiltro() {



        List<Hecho> hechosVisualizados = visualizador.obtenerHechosFiltrados(coleccion);

        Assertions.assertEquals(hechosVisualizados, coleccion.getHechos());
    }

}
