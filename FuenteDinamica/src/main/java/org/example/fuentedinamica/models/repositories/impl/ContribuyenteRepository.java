package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContribuyenteRepository implements IContribuyenteRepository {
    @Override
    public Contribuyente findById(Long id) {
        return null;
    };

    @Override
    public void save(Contribuyente contribuyente) {

    };

    @Override
    public void delete(Contribuyente contribuyente) {

    };

    @Override
    public List<Contribuyente> findAll() {
        return null;
    };
}
