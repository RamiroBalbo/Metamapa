package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ContribuyenteRepository implements IContribuyenteRepository {
    private List<Contribuyente> contribuyentes;

    public ContribuyenteRepository() {
        this.contribuyentes = new ArrayList<>();
    }

    @Override
    public Contribuyente findById(Long id) {
        return this.contribuyentes.stream().filter(contribuyente -> contribuyente.getId().equals(id)).findFirst().orElse(null);
    };

    @Override
    public void save(Contribuyente contribuyente) {
        contribuyente.setId((long) this.contribuyentes.size());
        this.contribuyentes.add(contribuyente);
    };
}
