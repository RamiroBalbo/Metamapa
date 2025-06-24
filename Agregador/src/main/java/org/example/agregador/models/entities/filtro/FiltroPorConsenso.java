package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;

public class FiltroPorConsenso extends Filtro{
    private AlgoritmoDeConsenso algoritmoDeConsenso;

    @Override
    protected Boolean condicion(Hecho hecho) {
        return switch (this.algoritmoDeConsenso) {
            case multiplesMenciones -> hecho.getEstadosDeConsenso().getMultiplesMenciones();
            case mayoriaSimple -> hecho.getEstadosDeConsenso().getMayoriaSimple();
            case absoluta -> hecho.getEstadosDeConsenso().getAbsoluta();
        };
    }
}
