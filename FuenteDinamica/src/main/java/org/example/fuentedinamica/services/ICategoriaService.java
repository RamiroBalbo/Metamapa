package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.services.impl.CategoriaService;

import java.util.List;
import java.util.UUID;

public interface ICategoriaService {
    Categoria create(String nombre);
    Categoria findById(UUID id);
    List<Categoria> findAll();
}
