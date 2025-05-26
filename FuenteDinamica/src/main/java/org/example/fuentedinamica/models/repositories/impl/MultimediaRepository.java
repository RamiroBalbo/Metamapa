package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;
@Repository
public class MultimediaRepository implements IMultimediaRepository {
    private List<Multimedia> multimedias;

    @Override
    public Multimedia findById(UUID id) {
        return this.multimedias.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public void save(Multimedia multimedia) {
        multimedia.setId(randomUUID());
        this.multimedias.add(multimedia);
    }
}
