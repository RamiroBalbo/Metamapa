package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.entities.Personas.Contribuyente;

import java.util.UUID;

public interface IMultimediaRepository {
    public Multimedia findById(UUID id);
    public void save(Multimedia multimedia);
}
