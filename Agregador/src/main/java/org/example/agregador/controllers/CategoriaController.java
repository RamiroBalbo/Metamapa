package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.services.impl.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categorias")
@Tag(name = "Categorías", description = "API para la gestión de categorías")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaOutputDTO>> getAllCategorias() {
        List<CategoriaOutputDTO> categorias = categoriaService.findAll();
        return ResponseEntity.status(200).body(categorias);
    }

    @GetMapping("/{id}")
    public CategoriaOutputDTO getCategoriaById(@PathVariable UUID id) {
        return categoriaService.findById(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaOutputDTO> createCategoria(@RequestBody CategoriaInputDTO request) {
        CategoriaOutputDTO nuevaCategoria = categoriaService.create(request.getNombre());
        return ResponseEntity.status(201).body(nuevaCategoria);
    }


    @PutMapping("/replace")
    public ResponseEntity<Void> replaceCategoria(@RequestParam CategoriaInputDTO vieja, @RequestParam CategoriaInputDTO nueva) {
        categoriaService.replaceCategoria(vieja, nueva);

        return ResponseEntity.status(204).build();
    }


}

