package org.example.agregador.strategies;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.function.Predicate;

public interface IAlgoritmoConsenso {
    void aplicarAlgoritmoDeConsenso(List<Hecho> hechos, Predicate<List<Hecho>> condicion, AlgoritmoDeConsenso algoritmo);
    void aplicarAlgoritmo(List<Hecho> hechos);
    AlgoritmoDeConsenso getTipoAlgoritmo();
}
