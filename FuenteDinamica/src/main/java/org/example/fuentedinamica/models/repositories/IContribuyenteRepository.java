package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;

import java.util.List;

public interface IContribuyenteRepository {
    public Contribuyente findById(Long id);
    public void save(Contribuyente contribuyente);
    public void delete(Contribuyente contribuyente);
    public List<Contribuyente> findAll();
}
