package domain.fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.ArrayList;
import java.util.List;

public class FuenteContribuyente extends Fuente {
    private List<Hecho> hechos;

    public FuenteContribuyente() {
        this.hechos = new ArrayList<Hecho>();
        this.origen = Origen.contribuyente;
    }

    public void agregar(Hecho hecho) {
        this.hechos.add(hecho);
    };

    @Override
    public List<Hecho> importarHechos() {
        return hechos;
    }
}
