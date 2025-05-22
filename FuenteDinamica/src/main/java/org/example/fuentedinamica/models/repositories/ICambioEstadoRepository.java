package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.CambioEstado;

import java.util.UUID;

public interface ICambioEstadoRepository {
    CambioEstado findById(UUID id);
    void save(CambioEstado cambioEstado);
}
