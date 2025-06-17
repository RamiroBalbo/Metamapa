package domain.fuente;

import domain.archivos.ConvertorDeCSV;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;

public abstract class FuenteCSV extends FuenteEstatica{

    private String pathArchivo;

    public FuenteCSV(String pathArchivo) {
        this.pathArchivo = pathArchivo;
    }

    @Override
    protected List<Hecho> obtenerHechos() {
        return ConvertorDeCSV.conseguirListaDeHechos(this.pathArchivo);
    }
}
