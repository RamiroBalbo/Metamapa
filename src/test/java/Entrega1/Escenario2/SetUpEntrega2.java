package Entrega1.Escenario2;

import domain.datos.Coleccion;
import domain.fuente.FuenteCSV;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import domain.persona.Visualizador;
import org.junit.jupiter.api.BeforeEach;

public class SetUpEntrega2 {

    protected Administrador admin;
    protected FuenteCSV fuente;
    protected Visualizador visualizador;
    protected Coleccion coleccion;

    @BeforeEach
    public void setup() {
        admin = new Administrador();
        coleccion = admin.crearColeccion("Colección prueba CSV", "Esto es una prueba de CSV");
        fuente = new FuenteCSV("desastres_naturales_argentina.csv");
        visualizador = new Visualizador();

    }
}
