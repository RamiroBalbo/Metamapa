package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.Personas.Administrador;
import org.example.fuentedinamica.models.entities.Personas.Contribuyente;

import java.util.UUID;

public interface IAdministradorRepository {
    Administrador findById(UUID id);
    void save(Administrador administrador);
}
