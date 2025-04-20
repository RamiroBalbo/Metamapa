package domain.fuente;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.ArrayList;
import java.util.List;

public class FuenteCargaManual extends Fuente {
    private List<Hecho> hechos;

    public FuenteCargaManual() {
        this.hechos = new ArrayList<Hecho>();
        this.origen = Origen.cargaManual;
    }

    public void agregar(Hecho hecho) {
        this.hechos.add(hecho);
    };

    @Override
    public List<Hecho> importarHechos() {
        return hechos;
    }
}
