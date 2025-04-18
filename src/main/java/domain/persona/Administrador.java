package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;
import domain.datos.Estado;

public class Administrador {
    //TODO: hacer metodo importarHechos(){}

    public void crearColeccion(String titulo, String descripcion) {
        Coleccion coleccion = new Coleccion(titulo, descripcion);
    }

    public void etiquetar(Hecho hecho, Etiquetas etiqueta) {
        hecho.setEtiqueta(etiqueta);
    }

    private Boolean logicaDenuncia(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= 500;
    }

    public void revisarDenuncias(Solicitud unaSolicitud) {
        if(logicaDenuncia(unaSolicitud)) {
            unaSolicitud.getHecho().eliminarHechoDeColeccion();
            unaSolicitud.setEstado(Estado.Aceptada);
        }else{
            unaSolicitud.setEstado(Estado.Rechazada);
        }

    }
}
