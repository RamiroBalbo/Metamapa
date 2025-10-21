package org.example.agregador.config.converters;

import java.util.UUID;

public interface HechoMapaProjection {
    String getTitulo();
    byte[] getId();
    Long getLatitud();
    Long getLongitud();
}
