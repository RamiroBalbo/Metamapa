package org.example.agregador.models.repositories;

import domain.datos.Coleccion;
import org.example.fuentedinamica.models.entities.Hecho;

import java.util.UUID;

public interface IColeccionesRepository {
    public void save(Hecho hecho);
    public Coleccion findById(UUID id);
}
