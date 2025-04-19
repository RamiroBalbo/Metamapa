package domain.persona;

import domain.archivos.ConvertorDeCSV;
import domain.archivos.HechoDTO;
import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;
import domain.datos.Estado;

import java.io.FileNotFoundException;
import java.util.List;


public class Administrador {

    public void crearColeccionConCsv(String titulo, String descripcion, String nombrearchivo) throws FileNotFoundException {

        Coleccion coleccion = new Coleccion(titulo, descripcion);

        List<HechoDTO> hechosDTO = ConvertorDeCSV.conseguirListaDeDTOs(nombrearchivo);

        for (HechoDTO dto : hechosDTO){
            Hecho hecho = convertirHechoDTOAHecho(dto);
            coleccion.agregarHecho(hecho);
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
