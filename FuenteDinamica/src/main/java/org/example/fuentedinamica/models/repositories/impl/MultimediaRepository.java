package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import static java.util.UUID.randomUUID;
@Repository
public class MultimediaRepository implements IMultimediaRepository {
    private List<Multimedia> multimedias;


    @Override
    public void save(Multimedia multimedia) {
        multimedia.setId(randomUUID());
        this.multimedias.add(multimedia);
    }
}
