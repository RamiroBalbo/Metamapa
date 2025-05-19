package org.example.agregador.models.repositories;

import org.example.fuentedinamica.models.entities.Hecho;
import java.util.UUID;

public interface IHechoRepository {
    public void save(Hecho hecho);
    public Hecho findById(UUID id);
}
