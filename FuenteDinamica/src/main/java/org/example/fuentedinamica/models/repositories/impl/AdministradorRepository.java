package org.example.fuentedinamica.models.repositories.impl;

import org.example.fuentedinamica.models.entities.Personas.Administrador;
import org.example.fuentedinamica.models.repositories.IAdministradorRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

@Repository
public class AdministradorRepository implements IAdministradorRepository {

    private List<Administrador> administradores;

    public AdministradorRepository() {
        this.administradores = new ArrayList<>();
    }

    @Override
    public Administrador findById(UUID id) {
        return this.administradores.stream().filter(administrador -> administrador.getId().equals(id)).findFirst().orElse(null);
    };

    @Override
    public void save(Administrador administrador) {
        administrador.setId(randomUUID());
        this.administradores.add(administrador);
    };
}
