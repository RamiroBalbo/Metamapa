package org.example.agregador.services;

import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;

public interface AdminService {
    void addHechoToColeccion(Hecho hecho, Coleccion coleccion);
}
