package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.services.ICategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private ICategoriaService categoriaService;

    @PostMapping
    public Categoria createCategoria(@RequestBody String nombre) {
        return this.categoriaService.create(nombre);
    }

    @GetMapping
    public List<Categoria> findAll() {
        return this.categoriaService.findAll();
    }

}