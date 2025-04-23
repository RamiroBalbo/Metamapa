package domain.fuente;

import domain.archivos.ConvertorDeCSV;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;

public class FuenteCSV extends Fuente{

    private String nombreArchivo;

    public FuenteCSV(String nombrearchivo) {
        this.nombreArchivo = nombrearchivo;
        this.origen = Origen.dataSet;
    }

    @Override
    public List<Hecho> importarHechos(){

        return ConvertorDeCSV.conseguirListaDeHechos(this.nombreArchivo);

    }
}
