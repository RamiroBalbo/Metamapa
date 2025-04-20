package domain.persona;

import domain.fuente.Importador;
import domain.datos.Coleccion;
import domain.datos.Solicitud;
import domain.datos.Estado;
import lombok.Setter;

@Setter
public class Administrador {
    private Importador importador;

    private Boolean logicaDenuncia(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= 500;
    }

    public void revisarDenuncias(Solicitud unaSolicitud, Coleccion coleccionMadre) {
        if(logicaDenuncia(unaSolicitud)) {
            coleccionMadre.remover(unaSolicitud.getHecho());
            unaSolicitud.setEstado(Estado.Aceptada);
        }else{
            unaSolicitud.setEstado(Estado.Rechazada);
        }
    }
}
