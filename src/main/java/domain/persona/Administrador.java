package domain.persona;

import domain.Fuente.Fuente;
import domain.Fuente.FuenteCSV;
import domain.Fuente.Importador;
import domain.archivos.ConvertorDeCSV;
import domain.archivos.HechoDTO;
import domain.datos.Coleccion;
import domain.datos.Etiquetas;
import domain.datos.Hecho;
import domain.datos.Solicitud;
import domain.datos.Estado;
import domain.filtros.Filtro;
import lombok.Setter;

import java.io.FileNotFoundException;
import java.util.List;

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
