package domain.persona;

import domain.datos.Hecho;
import domain.fuente.FuenteCargaManual;
import domain.fuente.Importador;
import domain.datos.Coleccion;
import domain.datos.Solicitud;
import domain.datos.Estado;

import java.time.LocalDateTime;
import java.util.Scanner;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Administrador {
    private Importador importador;
    private Integer longitudSuficiente = 500;

    public Coleccion crearColeccion(String nombre, String descripcion) {
        return new Coleccion(nombre, descripcion);
    }

    private Boolean longitudSuficiente(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= longitudSuficiente;
    }

    public void revisarDenuncia(Solicitud unaSolicitud, Coleccion unaColeccion) {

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
            }
        }

    }

    public void ponerHechoEnCargaManual(FuenteCargaManual fuente, Hecho hecho) {
        fuente.agregar(hecho);
    }

}