package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

public interface IColeccionesRepository {
    public void save(Coleccion coleccion);
    public Coleccion findById(UUID id);
    public List<Coleccion> findAll();
    public void update(Coleccion coleccion, List<Hecho> hechos);
    public void addHechoToColeccion(Hecho hecho, UUID coleccionId);
}
