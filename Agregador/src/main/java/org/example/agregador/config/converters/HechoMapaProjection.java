package org.example.agregador.config.converters;

import java.util.UUID;

public interface HechoMapaProjection {
    String getTitulo();
    byte[] getId(); // Cambiado de UUID a byte[] para evitar la conversión automática
    Long getLatitud();
    Long getLongitud();
}
