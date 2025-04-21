package Entrega1.Escenario3;

import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.persona.Administrador;
import domain.persona.Contribuyente;

import java.time.LocalDate;
public class SetUpEscenario3 {

    protected Administrador admin;
    protected FuenteCargaManual fuente;
    protected Hecho hecho;
    protected Contribuyente contribuyente;


    public void setup(){
        admin = new Administrador();
        fuente = new FuenteCargaManual();
        contribuyente = new Contribuyente();

        hecho = new Hecho(
                "Brote de enfermedad contagiosa causa estragos en San Lorenzo, Santa Fe",
                "Grave brote de enfermedad contagiosa ocurrió en las inmediaciones de San Lorenzo, Santa Fe. El incidente dejó varios heridos y daños materiales. Se ha declarado estado de emergencia en la región para facilitar la asistencia.",
                "Evento sanitario",
                -32.786098,
                -60.741543,
                LocalDate.of(2005,07,05)
        );

        fuente.agregar(hecho);
    }
}