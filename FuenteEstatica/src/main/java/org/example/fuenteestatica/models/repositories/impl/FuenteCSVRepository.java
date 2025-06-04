package org.example.fuenteestatica.models.repositories.impl;
import org.example.fuenteestatica.models.entities.fuentes.impl.FuenteCSV;
import org.example.fuenteestatica.models.entities.fuentes.impl.FuenteEstatica;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.repositories.IFuenteCsvRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class FuenteCSVRepository implements IFuenteCsvRepository {

    private List<FuenteEstatica> fuentes;

    public FuenteCSVRepository(@Value("${archivos.csv.path}") String archivoCSV) {
        this.fuentes = new ArrayList<>();
        for(String archivo : archivoCSV.split(",")){
            this.fuentes.add(new FuenteCSV(archivo));
        }
    }

    @Override
    public List<Hecho> obtenerHechos(){
        return fuentes.stream().flatMap(arc -> arc.obtenerHechos().stream()).collect(Collectors.toList());
    }

}
