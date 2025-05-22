package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.CambioEstado;
import org.example.fuentedinamica.models.repositories.ICambioEstadoRepository;

import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

public class CambioEstadoRepository implements ICambioEstadoRepository {
    private List<CambioEstado> cambiosDeEstado;

    @Override
    public CambioEstado findById(UUID id) {
        return this.cambiosDeEstado.stream().filter(cambioEstado -> cambioEstado.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public void save(CambioEstado cambioEstado) {
        cambioEstado.setId(randomUUID());
        this.cambiosDeEstado.add(cambioEstado);
    }
}
