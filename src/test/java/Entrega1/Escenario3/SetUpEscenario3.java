//package Entrega1.Escenario3;
//
//import domain.datos.Coleccion;
//import domain.datos.Hecho;
//import domain.fuente.FuenteCargaManual;
//import domain.persona.Administrador;
//import domain.persona.Contribuyente;
//import org.junit.jupiter.api.BeforeEach;
//
//import java.time.LocalDate;
//
//public class SetUpEscenario3 {
//
//    protected Administrador admin;
//    protected FuenteCargaManual fuente;
//    protected Hecho hecho;
//    protected Contribuyente contribuyente;
//    protected Coleccion coleccion;
//    protected Coleccion coleccion2;
//    protected String descripcion1 = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi.";
//    protected String descripcion2 = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum. Phasellus viverra nulla ut metus varius laoreet. Quisque rutrum.";
//
//@BeforeEach
//    public void setup() {
//        admin = new Administrador();
//        fuente = new FuenteCargaManual();
//        contribuyente = new Contribuyente();
//        coleccion = new Coleccion("Prueba", "Coleccion test3");
//        coleccion2= new Coleccion("Segunda","Segunda prueba para mas tests");
//
//        hecho = new Hecho(
//                "Brote de enfermedad contagiosa causa estragos en San Lorenzo, Santa Fe",
//                "Grave brote de enfermedad contagiosa ocurrió en las inmediaciones de San Lorenzo, Santa Fe. El incidente dejó varios heridos y daños materiales. Se ha declarado estado de emergencia en la región para facilitar la asistencia.",
//                "Evento sanitario",
//                -32.786098,
//                -60.741543,
//                LocalDate.of(2005, 07, 05)
//        );
//
//        fuente.agregar(hecho);
//    }
//}