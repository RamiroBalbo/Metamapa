package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.repositories.ICategoriaRepository;
import org.example.fuentedinamica.services.ICategoriaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CategoriaService implements ICategoriaService {

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private ModelMapper modelDTO;

    @Override
    public Categoria create(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.isEmpty()) {
            throw new ConflictException("El nombre de la categoria no puede estar vacío");
        }

        Categoria categoriaExistente = categoriaRepository.findByNombre(nombreCategoria);
        if (categoriaExistente != null) {
            return categoriaExistente;
        }

        Categoria nuevaCategoria = new Categoria(nombreCategoria);
        return categoriaRepository.save(nuevaCategoria);
    }

    @Override
    public List<Categoria> findAll() {
        return categoriaRepository.findAll();
    }

    public Categoria findById(UUID id) {return categoriaRepository.findById(id).orElse(null);}
}