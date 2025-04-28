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

    private CambioEstadoSolicitud dejarRegistro(Estado estado) { //Metodo auxiliar, esto no va porque se delega a una capa externa
        CambioEstadoSolicitud registro = new CambioEstadoSolicitud();
        registro.of(estado,this, LocalDateTime.now());
        return registro;
    }

    public Coleccion crearColeccion(String nombre, String descripcion) {
        return new Coleccion(nombre, descripcion);
    }

    public void revisarDenuncia(Solicitud unaSolicitud, Coleccion unaColeccion) {
        Estado estadoFinal=Estado.Rechazada;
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
        CambioEstadoSolicitud registro = this.dejarRegistro(estadoFinal); // esto no va aca, va en una capa externa. Lo dejo para mayor expresividad sobre como funciona
        unaSolicitud.setRegistroDeCambio(registro);
    }

    public void ponerHechoEnCargaManual(FuenteCargaManual fuente, Hecho hecho) {
        fuente.agregar(hecho);
    }

}