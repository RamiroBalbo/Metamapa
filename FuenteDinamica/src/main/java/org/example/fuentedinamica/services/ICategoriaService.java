package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.services.impl.CategoriaService;

import java.util.List;

public interface ICategoriaService {
    Categoria create(String nombre);

    List<Categoria> findAll();
}
