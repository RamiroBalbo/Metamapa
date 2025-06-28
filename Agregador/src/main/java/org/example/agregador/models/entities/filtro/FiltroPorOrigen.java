package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.aspectj.weaver.ast.Or;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

@Getter
public class FiltroPorOrigen extends Filtro {
    private Origen origen;

    public FiltroPorOrigen(Origen origen) {
        super(TipoFiltro.FILTRO_POR_ORIGEN);
        this.origen = origen;
    }

    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getOrigen() == this.origen;
    }
}
