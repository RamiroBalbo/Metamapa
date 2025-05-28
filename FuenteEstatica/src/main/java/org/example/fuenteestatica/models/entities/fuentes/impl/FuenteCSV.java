package org.example.fuenteestatica.models.entities.fuentes.impl;

import org.example.fuenteestatica.models.entities.convertores.ConvertorDeCSV;
import org.example.fuenteestatica.models.entities.Hecho;

import java.util.List;

public class FuenteCSV extends FuenteEstatica {

    private String pathArchivo;

    public FuenteCSV(String pathArchivo) {


        this.pathArchivo = pathArchivo;
    }

    @Override
    public List<Hecho> obtenerHechos() {
        return ConvertorDeCSV.conseguirListaDeHechos(this.pathArchivo);
    }
}