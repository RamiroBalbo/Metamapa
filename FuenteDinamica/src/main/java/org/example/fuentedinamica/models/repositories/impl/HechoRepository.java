package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class HechoRepository implements IHechoRepository {
    @Override
    public Hecho findById(Long id) {
        return null;
    };

    @Override
    public void save(Hecho hecho) {

    };

    @Override
    public void delete(Hecho hecho) {

    };

    @Override
    public List<Hecho> findAll() {
        return null;
    };
}
