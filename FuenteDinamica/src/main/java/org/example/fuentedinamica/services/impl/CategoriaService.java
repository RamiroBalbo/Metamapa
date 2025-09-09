package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.repositories.ICategoriaRepository;
import org.example.fuentedinamica.services.ICategoriaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService implements ICategoriaService {

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Override
    public Categoria create(String titulo) {

        if (categoriaRepository.findByTitulo(titulo)) {
            throw new ConflictException("Ya existe una categoria con ese titulo");
        }

        Categoria categoria = new Categoria();
        categoria.setTitulo(titulo);

        return categoriaRepository.save(categoria);
    }
}
