package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;

public class Administrador {
    //TODO: hacer metodo importarHEchos(){}

    public void crearColeccion(String titulo, String descripcion) {
        Coleccion coleccion = new Coleccion(titulo, descripcion);
    }

    public void etiquetar(Hecho hecho, Etiquetas etiqueta) {
        hecho.setEtiqueta(etiqueta);
    }

    public Boolean aceptarDenuncia(Hecho hecho) {
        //TODO: hacer metodo aceptarDenuncia(){}
        return true;
    }

    public void revisarDenuncias(Hecho hecho) {
        if (aceptarDenuncia(hecho)) {
            hecho.eliminarHechoDeColeccion();
        }
    }
}
