package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;

import java.util.List;
import java.util.UUID;

public interface IContribuyenteRepository {
    public Contribuyente findById(UUID id);
    public void save(Contribuyente contribuyente);
}
