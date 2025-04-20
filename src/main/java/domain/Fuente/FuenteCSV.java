package domain.Fuente;

import domain.archivos.ConvertorDeCSV;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.io.FileNotFoundException;
import java.util.List;


public class FuenteCSV extends Fuente{

    private String nombrearchivo;
    private Origen origen = Origen.dataSet;

    public FuenteCSV(String nombrearchivo) {
        this.nombrearchivo = nombrearchivo;
    }

    @Override
    public List<Hecho> importarHechos(){

        return ConvertorDeCSV.conseguirListaDeHechos(nombrearchivo);

    }
}
