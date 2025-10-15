package org.example.agregador.models.entities.proyeccion;

import java.util.UUID;

public interface HechoMapaProjection {
    String getTitulo();
    UUID getId(); // Spring Data sabrá cómo convertir el byte[] a UUID aquí
    Long getLatitud();
    Long getLongitud();
}
