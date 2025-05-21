package org.example.agregador.services;

import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;

public interface IAdminService {
    void addHechoToColeccion(Hecho hecho, Coleccion coleccion);
}
