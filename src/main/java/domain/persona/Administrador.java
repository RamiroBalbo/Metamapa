package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;

public class Administrador {
    //TODO: hacer metodo importarHEchos(){}

    public void crearColeccion(String titulo, String descripcion) {
        Coleccion coleccion = new Coleccion(titulo, descripcion);
    }

    public void etiquetar(Hecho hecho, Etiquetas etiqueta) {
        hecho.setEtiqueta(etiqueta);
    }

    public Boolean aceptarDenuncia(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= 500;
    }

    public void revisarDenuncias(Solicitud unaSolicitud) {
        if(aceptarDenuncia(unaSolicitud)) {
            unaSolicitud.getHecho().eliminarHechoDeColeccion();
            unaSolicitud.setDescripcion("Aceptada");
        }else{
            unaSolicitud.setDescripcion("Rechazada");
        }

    }

    //TODO:Modelar el enum de los estados y modificarlos en revisarDenuncias()
}
