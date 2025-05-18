package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class HechoRepository implements IHechoRepository {
    private List<Hecho> hechos;

    public HechoRepository() {
        this.hechos = new ArrayList<>();
    }

    @Override
    public Hecho findById(Long id) {
        return this.hechos.stream().filter(hecho -> hecho.getId().equals(id)).findFirst().orElse(null);
    };

    @Override
    public void save(Hecho hecho) {
        hecho.setId((long) this.hechos.size());
        this.hechos.add(hecho);
    };

}
