package domain.Fuente;

import domain.archivos.ConvertorDeCSV;
import domain.datos.Hecho;

import java.io.FileNotFoundException;
import java.util.List;


public class FuenteCSV implements Fuente{

    private String nombrearchivo;

    @Override
    public List<Hecho> importarHechos(){

        return ConvertorDeCSV.conseguirListaDeHechos(nombrearchivo);

    }

    public FuenteCSV(String nombrearchivo) {
        this.nombrearchivo = nombrearchivo;
    }
}
