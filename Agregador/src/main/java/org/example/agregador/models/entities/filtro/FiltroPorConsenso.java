package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;

import static org.example.agregador.models.consenso.AlgoritmoDeConsenso.*;

@Getter
public class FiltroPorConsenso extends Filtro{
    private AlgoritmoDeConsenso algoritmoDeConsenso;

    public FiltroPorConsenso(AlgoritmoDeConsenso algoritmoDeConsenso) {
        super(TipoFiltro.FILTRO_POR_CONSENSO);
        this.algoritmoDeConsenso = algoritmoDeConsenso;
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return switch (this.algoritmoDeConsenso) {
            case sinFiltro -> true;
            case multiplesMenciones -> hecho.getAlgoritmosDeConsenso().contains(multiplesMenciones);
            case mayoriaSimple -> hecho.getAlgoritmosDeConsenso().contains(mayoriaSimple);
            case absoluta -> hecho.getAlgoritmosDeConsenso().contains(absoluta);
        };
    }
}
