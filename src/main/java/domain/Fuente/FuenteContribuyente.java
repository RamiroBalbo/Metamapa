package domain.Fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.ArrayList;
import java.util.List;

public class FuenteContribuyente extends Fuente {
    private List<Hecho> hechos;
    private Origen origen = Origen.contribuyente;

    public FuenteContribuyente() {
        this.hechos = new ArrayList<Hecho>();
    }

    public void agregar(Hecho hecho) {
        this.hechos.add(hecho);
    };

    @Override
    public List<Hecho> importarHechos() {
        return hechos;
    }
}
