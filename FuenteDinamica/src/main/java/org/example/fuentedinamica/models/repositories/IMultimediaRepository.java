package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Multimedia;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IMultimediaRepository {
    Multimedia findById(UUID id);
    void save(Multimedia multimedia);
}
