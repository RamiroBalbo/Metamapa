package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;

public class FiltroPorConsenso extends Filtro{
    private AlgoritmoDeConsenso algoritmoDeConsenso;

    @Override
    protected Boolean condicion(Hecho hecho) {
        return switch (this.algoritmoDeConsenso) {
            case multiplesMenciones -> hecho.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.multiplesMenciones);
            case mayoriaSimple -> hecho.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.mayoriaSimple);
            case absoluta -> hecho.getAlgoritmosDeConsenso().contains(AlgoritmoDeConsenso.absoluta);
        };
    }
}
