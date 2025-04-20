package domain.Fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;

public class FuenteContribuyente implements Fuente {
    private List<Hecho> hechos;

    @Override
    public List<Hecho> importarHechos() {
        return hechos;
    }
}
