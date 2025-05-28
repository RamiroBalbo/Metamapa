package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

public interface IHechoRepository {
    public List<Hecho> findAll();
    public Hecho findById(UUID id);
    public Hecho save(Hecho hecho);
    public void update(Hecho hecho) throws Exception;
    public Hecho findByTitulo(String titulo);
}
