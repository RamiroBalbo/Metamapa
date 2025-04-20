package domain.persona;

import domain.Fuente.Fuente;
import domain.archivos.ConvertorDeCSV;
import domain.archivos.HechoDTO;
import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;
import domain.datos.Estado;
import domain.filtros.Filtro;

import java.io.FileNotFoundException;
import java.util.List;


public class Administrador {

    public void crearColeccionConCsv(String titulo, String descripcion, String nombrearchivo) throws FileNotFoundException {

        Coleccion coleccion = new Coleccion(titulo, descripcion);

        List<HechoDTO> hechosDTO = ConvertorDeCSV.conseguirListaDeDTOs(nombrearchivo);

        for (HechoDTO dto : hechosDTO){
            Hecho hecho = convertirHechoDTOAHecho(dto);
            coleccion.agregar(hecho);
        }

    }



    private Hecho convertirHechoDTOAHecho(HechoDTO dto) {
        //TODO: PASAR ESTO A CONVERTORCSV Y QUE DEVUELTA DIRECTAMENTE UNA LISTA DE HECHOS ALVARO
    }

    public void etiquetar(Hecho hecho, Etiquetas etiqueta) {
        hecho.setEtiqueta(etiqueta);
    }

    private Boolean logicaDenuncia(Solicitud unaSolicitud) {
        return unaSolicitud.getDescripcion().length() >= 500;
    }

    public void revisarDenuncias(Solicitud unaSolicitud, Coleccion coleccionMadre) {
        if(logicaDenuncia(unaSolicitud)) {
            coleccionMadre.eliminarHecho(unaSolicitud.getHecho());
            unaSolicitud.setEstado(Estado.Aceptada);
        }else{
            unaSolicitud.setEstado(Estado.Rechazada);
        }
    }
}
