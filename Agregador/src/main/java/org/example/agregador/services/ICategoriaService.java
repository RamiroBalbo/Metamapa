package org.example.agregador.services;

import org.example.agregador.models.entities.Categoria;

public interface ICategoriaService {
    Categoria create(String nombre);
    void replaceCategoria(String nombre, String nuevoNombre);
}
