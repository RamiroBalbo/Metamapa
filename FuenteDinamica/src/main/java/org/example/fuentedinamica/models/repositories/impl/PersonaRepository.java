package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.repositories.IPersonaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

@Repository
public class PersonaRepository implements IPersonaRepository {
    private List<Persona> contribuyentes;

    public PersonaRepository() {
        this.contribuyentes = new ArrayList<>();
    }

    @Override
    public Persona findById(UUID id) {
        return this.contribuyentes.stream().filter(contribuyente -> contribuyente.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public void save(Persona contribuyente) {
        contribuyente.setId(randomUUID());
        this.contribuyentes.add(contribuyente);
    }
}
