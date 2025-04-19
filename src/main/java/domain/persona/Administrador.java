package domain.persona;

import domain.archivos.ConvertorDeCSV;
import domain.archivos.HechoDTO;
import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;

import java.io.FileNotFoundException;
import java.util.List;


public class Administrador {

    public void llenarColeccionConCsv(Coleccion coleccion, String nombrearchivo) throws FileNotFoundException {

        List<HechoDTO> hechosDTO = ConvertorDeCSV.conseguirListaDeDTOs(nombrearchivo);

        for (HechoDTO dto : hechosDTO){
            Hecho hecho = convertirHechoDTOAHecho(dto);
            coleccion.aniadirHecho(hecho);
        }

    }



    private Hecho convertirHechoDTOAHecho(HechoDTO dto) {
        //TODO: Ver tema de que todos los campos en hecho son obligatorios
    }

    public void crearColeccion(String titulo, String descripcion) {
        Coleccion coleccion = new Coleccion(titulo, descripcion);
        //TODO: Discutir darle un retorno y quizas borrar directamente este metodo
    }

    public void etiquetar(Hecho hecho, Etiquetas etiqueta) {
        hecho.setEtiqueta(etiqueta);
    }

    //TODO: Rama: cuando se acepta la solicitud se elimina el hecho, charlarlo quizas revisar denuncia esta de mas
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
