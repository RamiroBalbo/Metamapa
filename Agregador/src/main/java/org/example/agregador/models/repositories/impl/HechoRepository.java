package org.example.agregador.models.repositories.impl;

import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class HechoRepository implements IHechoRepository {
    private List<Hecho> hechos;

    public HechoRepository() {
        this.hechos = new ArrayList<>();
    }

    @Override
    public Hecho findById(UUID id) {
        return this.hechos.stream().filter(hecho -> hecho.getId().equals(id)).findFirst().orElse(null);
    };

    @Override
    public void save(Hecho hecho) {
        hecho.setId(UUID.randomUUID());
        this.hechos.add(hecho);
    };

}