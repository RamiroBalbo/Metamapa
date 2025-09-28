package org.example.agregador.strategies;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public interface IAlgoritmoConsenso {

    default void aplicarAlgoritmoDeConsenso(List<Hecho> hechos, Predicate<List<Hecho>> condicion, AlgoritmoDeConsenso algoritmo) {
        Map<String, List<Hecho>> agrupadosPorTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));

        for (List<Hecho> grupo : agrupadosPorTitulo.values()) {
            if (condicion.test(grupo)) {
                grupo.forEach(hecho -> hecho.marcarConsenso(algoritmo));
            }
        }
    }

    void aplicarAlgoritmo(List<Hecho> hechos);
    AlgoritmoDeConsenso getTipoAlgoritmo();
}
