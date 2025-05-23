package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Personas.Contribuyente;

import java.util.UUID;

public interface IContribuyenteRepository {
    public Contribuyente findById(UUID id);
    public void save(Contribuyente contribuyente);
}
