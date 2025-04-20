package domain.Fuente;

import domain.datos.Hecho;

import java.util.ArrayList;
import java.util.List;

public class FuenteContribuyente implements Fuente {
    private List<Hecho> hechos;

    public FuenteContribuyente() {
        this.hechos = new ArrayList<Hecho>();
    }

    public void agregarHecho(Hecho hecho) {
        this.hechos.add(hecho);
    };

    @Override
    public List<Hecho> importarHechos() {
        return hechos;
    }
}
