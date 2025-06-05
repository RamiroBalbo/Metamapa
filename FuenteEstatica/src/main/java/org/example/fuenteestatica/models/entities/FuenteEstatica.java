package org.example.fuenteestatica.models.entities;

import org.example.fuentedinamica.models.entities.Persona;
import org.example.utils.MapperDAO.MapperDAO;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class FuenteEstatica {
    private UUID id;
    private String path;
    private Persona administrador;

    public List<Hecho> importHechoFromFile() throws IOException {
        return MapperDAO.map(this.path, Hecho.class);
    }


}
