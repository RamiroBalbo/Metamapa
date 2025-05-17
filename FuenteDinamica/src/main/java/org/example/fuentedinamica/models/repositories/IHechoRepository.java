package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Hecho;

import java.util.List;

public interface IHechoRepository {
    public Hecho findById(Long id);
    public void save(Hecho hecho);
    public void delete(Hecho hecho);
    public List<Hecho> findAll();
}
