package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Personas.Contribuyente;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

@Repository
public class ContribuyenteRepository implements IContribuyenteRepository {
    private List<Contribuyente> contribuyentes;

    public ContribuyenteRepository() {
        this.contribuyentes = new ArrayList<>();
    }

    @Override
    public Contribuyente findById(UUID id) {
        return this.contribuyentes.stream().filter(contribuyente -> contribuyente.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public void save(Contribuyente contribuyente) {
        contribuyente.setId(randomUUID());
        this.contribuyentes.add(contribuyente);
    }
}
