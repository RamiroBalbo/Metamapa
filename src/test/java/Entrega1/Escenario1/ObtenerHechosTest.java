package Entrega1.Escenario1;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ObtenerHechosTest extends SetUp {
    @Test
    @DisplayName("Un visualizador puede obtener la misma lista de hechos al visualizar sin filtros")
    public void ObtenerHechos() {

        List<Hecho> hechosVisualizados = visualizador.obtenerHechosFiltrados(coleccion);

        Assertions.assertEquals(hechosVisualizados, coleccion.getHechos().size());
    }
}
