package org.example.fuenteestatica.models.entities;

import org.example.utils.MapperDAO.MapperDAO;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class FuenteEstatica {
    private UUID id;
    private String path;
    private Persona administrador;
    private FormatoArchivo

    public List<Hecho> importHechosFromFile() throws IOException {
        return MapperDAO.map(this.path, Hecho.class);
    }

    //TODO: Quizas implementar un metodo el cual valide el tamanio de la imagen, fijarse tambien en FuenteDinamica -> Multimedia

    //TODO: Validar formato, verificar como esta hehco en Multimedia fuente dinamica
}
