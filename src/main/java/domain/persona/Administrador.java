package domain.persona;

import domain.fuente.Importador;
import domain.datos.Coleccion;
import domain.datos.Solicitud;
import domain.datos.Estado;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Administrador {
    private Importador importador;

    public Coleccion crearColeccion(String nombre, String descripcion) {
        return new Coleccion(nombre, descripcion);
    }

    private Boolean logicaDenuncia(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= 500;
    }

    public void revisarDenuncias(Solicitud unaSolicitud, Coleccion coleccionMadre) {
        if(logicaDenuncia(unaSolicitud)) {
            coleccionMadre.removerHecho(unaSolicitud.getHecho());
            unaSolicitud.setEstado(Estado.Aceptada);
        }else{
            unaSolicitud.setEstado(Estado.Rechazada);
        }
    }
}
