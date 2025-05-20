package org.example.fuenteproxy;

import domain.datos.Hecho;
import java.util.List;

public interface FuenteProxy {
    List<Hecho> obtenerHechos();
}
