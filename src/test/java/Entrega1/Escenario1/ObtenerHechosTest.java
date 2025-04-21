package Entrega1.Escenario1;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ObtenerHechosTest extends SetUp {
    @Test
    public void ObtenerHechos() {

        Administrador admin = new Administrador();
        FuenteCargaManual fuente = new FuenteCargaManual();

        Coleccion coleccion = admin.crearColeccion("Colección prueba", "Esto es una prueba");

        coleccion.agregar(hecho1);
        coleccion.agregar(hecho2);
        coleccion.agregar(hecho3);
        coleccion.agregar(hecho4);
        coleccion.agregar(hecho5);

        List<Hecho> hechos = coleccion.getHechos();

        assertEquals(5, coleccion.getHechos().size());
    }
}
