package domain.fuente;

import domain.archivos.ConvertorDeCSV;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;

public class FuenteCSV extends Fuente{

    private String pathArchivo;

    public FuenteCSV(String pathArchivo) {
        this.pathArchivo = pathArchivo;
        this.origen = Origen.dataSet;
    }

    @Override
    protected List<Hecho> obtenerHechos() {
        return ConvertorDeCSV.conseguirListaDeHechos(this.pathArchivo);
    }
}
