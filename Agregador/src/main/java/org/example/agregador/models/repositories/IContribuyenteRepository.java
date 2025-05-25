package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Personas.Contribuyente;

import java.util.UUID;

public interface IContribuyenteRepository {
    public Contribuyente findById(UUID id);
    public void save(Contribuyente contribuyente);
}
