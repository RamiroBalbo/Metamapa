package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.inputDTOs.CategoriaDTO;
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
    public Categoria createCategoria(@RequestBody CategoriaDTO dto) {
        return this.categoriaService.create(dto.getNombre());
    }

    @GetMapping
    public List<Categoria> findAll() {
        return this.categoriaService.findAll();
    }

}