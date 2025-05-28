package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

@Repository
public class HechoRepository implements IHechoRepository {
    private List<Hecho> hechos;

    public HechoRepository() {
        this.hechos = new ArrayList<>();
    }

    @Override
    public List<Hecho> findAll() {
        return this.hechos;
    }

    @Override
    public Hecho findById(UUID id) {
        return this.hechos.stream().filter(hecho -> hecho.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public Hecho findByTitulo(String titulo) {
        return this.hechos.stream().filter(hecho -> hecho.getTitulo().equals(titulo)).findFirst().orElse(null);
    }

    @Override
    public Hecho save(Hecho hecho) {
        hecho.setId(randomUUID());
        this.hechos.add(hecho);
        return hecho;
    }

    @Override
    public void update(Hecho hechoActualizado) throws Exception {
        //En un futuro esto se va a mejorar con una base de datos
        Hecho hechoExistente = findById(hechoActualizado.getId());
        if (hechoExistente == null) {
            throw new Exception("No existe el hecho con el id " + hechoActualizado.getId());
        }

        hechos.remove(hechoExistente);
        hechos.add(hechoActualizado);
    }

}
