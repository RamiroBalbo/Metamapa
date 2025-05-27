package org.example.fuenteestatica.models.repositories;
import org.example.fuenteestatica.models.entities.fuentes.impl.FuenteEstatica;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.springframework.beans.factory.annotation.Value;
import org.example.fuenteestatica.models.entities.fuentes.impl.FuenteCSV;
import org.example.fuenteestatica.models.entities.Hecho;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FuenteCSVRepository implements IFuenteEstaticaRepository {
    private FuenteEstatica fuente;

    public FuenteCSVRepository(@Value("${archivo.csv1.path}") String pathArchivo) {
        this.fuente = new FuenteCSV(pathArchivo);
    }

    @Override
    public List<Hecho> obtenerHechos(){
        return fuente.obtenerHechos();
    }

}
