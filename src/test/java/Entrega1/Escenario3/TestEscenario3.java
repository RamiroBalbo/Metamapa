package Entrega1.Escenario3;

import domain.datos.Estado;
import domain.datos.Hecho;
import domain.datos.Solicitud;
import domain.datos.Coleccion;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

public class TestEscenario3 extends SetUpEscenario3{

    private Solicitud solicitud1;

    @org.junit.jupiter.api.Test
    @DisplayName("Se crea una denuncia y se rechaza, ademas se verifica que todo lo que se pide sea correcto")
    public void rechazarDenuncia(){
        solicitud1 = contribuyente.denunciarHecho(descripcion1,hecho);

        assertEquals(Estado.Pendiente, hecho.getEstadoDenuncias()); // se verifica que esta pendiente

        admin.revisarDenuncia(solicitud1,coleccion); // se la revisa y se rechaza
        coleccion2.agregarHecho(hecho);
        assertEquals(Estado.Rechazada, hecho.getEstadoDenuncias()); //tambien se puede ver el estado de la solicitud

        boolean estaEnColeccion2 = coleccion2.getHechos().contains(hecho); // si se puede agregar a otra coleccion /poner coleccion2
        assertTrue(estaEnColeccion2);

        assertEquals(Estado.Rechazada, hecho.getEstadoDenuncias()); // quedo rechazada
    }

}