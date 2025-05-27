package org.example.agregador.models.repositories.impl;


import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class ColeccionesRepository implements IColeccionesRepository {
    private List<Coleccion> colecciones;

    @Override
    public ColeccionesRepository() {
        this.colecciones = new ArrayList<>();
    }

    @Override
    public Coleccion findById(UUID id) {
        return this.colecciones.stream().filter(coleccion -> coleccion.getIdColeccion().equals(id)).findFirst().orElse(null);
    }

    @Override
    public List<Coleccion> findAll() {
        return this.colecciones;
    }

    @Override
    public void save(Coleccion coleccion) {
        this.colecciones.add(coleccion);
    }

    @Override
    public void update(Coleccion coleccion, List<Hecho> hechos) {
        List<Hecho> hechosCopia = new ArrayList<>(hechos);

        coleccion.getCriteriosDePertenencia().forEach(pertenencia -> pertenencia.aplicarFiltro(hechosCopia));
        coleccion.getHechos().addAll(hechosCopia);
    }

    @Override
    public void addHechoToColeccion(Hecho hecho, UUID coleccionId){
        findById(coleccionId).getHechos().add(hecho);
    }


}
