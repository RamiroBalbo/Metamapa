package domain.persona;

import domain.datos.*;
import domain.fuente.FuenteCargaManual;
import domain.fuente.Importador;


import java.time.LocalDateTime;
import java.util.Scanner;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Administrador {
    private Importador importador;
    private Integer longitudSuficiente = 500;

    private Boolean longitudSuficiente(Solicitud unaSolicitud) { // Metodo auxiliar
        return unaSolicitud.getDescripcion().length() >= longitudSuficiente;
    }

    private CambioEstadoHecho dejarRegistro(Estado estado,Solicitud unaSolicitud) { //Metodo auxiliar
        CambioEstadoHecho registro = new CambioEstadoHecho();
        registro.of(estado,this,unaSolicitud, LocalDateTime.now(),unaSolicitud.getContribuyente());
        return registro;
    }

    public Coleccion crearColeccion(String nombre, String descripcion) {
        return new Coleccion(nombre, descripcion);
    }

    public void revisarDenuncia(Solicitud unaSolicitud, Coleccion unaColeccion) {
        Estado estadoFinal=Estado.Rechazada;
        unaSolicitud.setFechaDeResolucion(LocalDateTime.now());
        unaSolicitud.setEstado(Estado.Rechazada);
        unaSolicitud.getHecho().setEstadoDenuncias(Estado.Rechazada);

        if (longitudSuficiente(unaSolicitud)) {
            System.out.print("Longitud de solicitud correcta. ¿Aceptar denuncia? (true/false): ");
            Scanner input = new Scanner(System.in);
            boolean ingresoAdmin = input.nextBoolean();

            if (ingresoAdmin) {
                unaSolicitud.setEstado(Estado.Aceptada);
                unaSolicitud.getHecho().setEstadoDenuncias(Estado.Aceptada);
                unaColeccion.removerHecho(unaSolicitud.getHecho());
                estadoFinal = Estado.Aceptada;
            }
        }
        CambioEstadoHecho registro = this.dejarRegistro(estadoFinal,unaSolicitud);
        unaSolicitud.getHecho().registrarCambioEstado(registro);
    }

    public void ponerHechoEnCargaManual(FuenteCargaManual fuente, Hecho hecho) {
        fuente.agregar(hecho);
    }

}