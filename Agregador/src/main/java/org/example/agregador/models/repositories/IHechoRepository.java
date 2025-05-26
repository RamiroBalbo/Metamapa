package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

public interface IHechoRepository {
    public void save(Hecho hecho);
    public void saveAll(List<Hecho> hechos);
    public Hecho findById(UUID id);
    public List<Hecho> findAll();
    public void changeEstadoDenuncia(UUID hechoId, Boolean estado);
}
