//package Entrega1.Escenario2;
//
//import domain.datos.Coleccion;
//import domain.datos.Hecho;
//import domain.fuente.FuenteCSV;
//import domain.fuente.FuenteCargaManual;
//import domain.persona.Administrador;
//import domain.persona.Visualizador;
//import org.junit.jupiter.api.BeforeEach;
//
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//
//public class SetUpEntrega2 {
//
//    protected Administrador admin;
//    protected FuenteCSV fuente;
//    protected Visualizador visualizador;
//    protected Coleccion coleccion;
//    protected Hecho hechoDeComparacion;
//
//    @BeforeEach
//    public void setup() {
//        admin = new Administrador();
//        coleccion = admin.crearColeccion("Colección prueba CSV", "Esto es una prueba de CSV");
//        fuente = new FuenteCSV("desastres_naturales_argentina.csv");
//        visualizador = new Visualizador();
//
//
//        String fechaDelHecho = "21/12/2007";
//
//        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//        LocalDate fecha = LocalDate.parse(fechaDelHecho, formato);
//
//        hechoDeComparacion = new Hecho("Ráfagas de más de 100 km/h causa estragos en San Vicente, Misiones",
//                "La región de San Vicente en Misiones sufrió los efectos de una intensa ráfagas de más de 100 km/h. " +
//                        "El incidente obligando a evacuar a residentes de la zona. " +
//                        "Se ha convocado al comité de crisis para coordinar las acciones de respuesta.",
//                "Ráfagas de más de 100 km/h",
//                -27.029465, -54.436559, fecha);
//
//
//        coleccion.setFuente(fuente);
//        coleccion.agregarHechosDeFuenteSegunCriterios();
//    }
//}
