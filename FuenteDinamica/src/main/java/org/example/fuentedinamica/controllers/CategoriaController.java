package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.inputDTOs.CategoriaDTO;
import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.services.ICategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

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

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> getCategoriaById(@PathVariable UUID id) {
        Categoria categoria = categoriaService.findById(id);
        return ResponseEntity.status(200).body(categoria);
    }

}