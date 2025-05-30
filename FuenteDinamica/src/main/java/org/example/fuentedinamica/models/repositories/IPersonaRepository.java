package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Persona;

import java.util.UUID;

public interface IPersonaRepository {
    public Persona findById(UUID id);
    public void save(Persona contribuyente);
}
