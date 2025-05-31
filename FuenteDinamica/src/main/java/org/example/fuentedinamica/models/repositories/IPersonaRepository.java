package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Persona;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IPersonaRepository {
    Persona findById(UUID id);
    void save(Persona contribuyente);
}
