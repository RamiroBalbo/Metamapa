package org.example.agregador.utils;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.strategies.AlgoritmoAbsoluto;
import org.example.agregador.strategies.AlgoritmoMayoriaSimple;
import org.example.agregador.strategies.AlgoritmoMultiplesMenciones;
import org.example.agregador.strategies.IAlgoritmoConsenso;

public class AlgoritmoInputFactory {

    public static IAlgoritmoConsenso obtenerAlgoritmo(AlgoritmoDeConsenso algoritmo) {
        return switch (algoritmo) {
            case multiplesMenciones -> new AlgoritmoMultiplesMenciones();
            case mayoriaSimple -> new AlgoritmoMayoriaSimple();
            case absoluta -> new AlgoritmoAbsoluto();
            case sinFiltro -> null; // TODO: No me acuerdo que pasaba
        };
    }
}