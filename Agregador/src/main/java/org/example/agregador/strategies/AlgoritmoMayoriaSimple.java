package org.example.agregador.strategies;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AlgoritmoMayoriaSimple implements IAlgoritmoConsenso {

    @Override
    public AlgoritmoDeConsenso getTipoAlgoritmo(){
        return AlgoritmoDeConsenso.mayoriaSimple;
    }

    @Override
    public void aplicarAlgoritmo(List<Hecho> hechos) {
        Set<Origen> origenesTotales = EnumSet.allOf(Origen.class);
        int total = origenesTotales.size();
        int minimo = (int) Math.ceil(total / 2.0);

        aplicarAlgoritmoDeConsenso(hechos,grupo ->
                {
                    Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                    return origenes.size() >= minimo;
                },
                AlgoritmoDeConsenso.mayoriaSimple
        );
    }
}
