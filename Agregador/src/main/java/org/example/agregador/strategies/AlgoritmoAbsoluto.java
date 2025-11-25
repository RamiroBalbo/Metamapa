package org.example.agregador.strategies;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AlgoritmoAbsoluto implements IAlgoritmoConsenso {

    @Override
    public AlgoritmoDeConsenso getTipoAlgoritmo(){
        return AlgoritmoDeConsenso.absoluta;
    }

    @Override
    public void aplicarAlgoritmo(List<Hecho> hechos) {
        Set<Origen> origenesTotales = EnumSet.allOf(Origen.class);

        aplicarAlgoritmoDeConsenso(
                hechos,
                grupo -> {
                    Set<Origen> origenesPresentes = grupo.stream()
                            .map(Hecho::getOrigen)
                            .collect(Collectors.toSet());

                    boolean tieneTodosLosOrigenes = origenesPresentes.containsAll(origenesTotales);

                    boolean sonIdenticos = new HashSet<>(grupo).size() == 1;


                    return tieneTodosLosOrigenes && sonIdenticos;
                },
                AlgoritmoDeConsenso.absoluta
        );
    }
}
