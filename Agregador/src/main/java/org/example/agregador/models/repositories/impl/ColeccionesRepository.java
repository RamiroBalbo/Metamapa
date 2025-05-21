package org.example.agregador.models.repositories.impl;


import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class ColeccionesRepository implements IColeccionesRepository {
    private List<Coleccion> colecciones;

    public ColeccionesRepository() {
        this.colecciones = new ArrayList<>();
    }


    public Coleccion findById(UUID id) {
        return this.colecciones.stream().filter(coleccion -> coleccion.getIdColeccion().equals(id)).findFirst().orElse(null);
    }

    public List<Coleccion> findAll() {
        return this.colecciones;
    }


    public void save(Coleccion coleccion) {
        this.colecciones.add(coleccion);
    }
}
