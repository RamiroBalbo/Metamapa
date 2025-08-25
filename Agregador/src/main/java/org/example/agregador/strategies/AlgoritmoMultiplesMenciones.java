package org.example.agregador.strategies;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AlgoritmoMultiplesMenciones implements IAlgoritmoConsenso{

    @Override
    public void aplicarAlgoritmo(List<Hecho> hechos) {
        aplicarAlgoritmoDeConsenso(
                hechos,
                grupo -> {
                    Set<Hecho> setHechos = new HashSet<>(grupo);
                    Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                    return setHechos.size() == 1 && origenes.size() >= 2;
                },
                AlgoritmoDeConsenso.multiplesMenciones
        );
    }
}
