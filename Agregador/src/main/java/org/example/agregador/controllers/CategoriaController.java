package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.CategoriaDTO;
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
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaOutputDTO>> getAllCategorias() {
        List<CategoriaOutputDTO> categorias = categoriaService.findAll();
        return ResponseEntity.status(200).body(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaOutputDTO> getCategoriaById(@PathVariable UUID id) {
        CategoriaOutputDTO categoria = categoriaService.findById(id);
        return ResponseEntity.status(200).body(categoria);

    }

    @PostMapping
    public ResponseEntity<?> createCategoria(@RequestBody CategoriaDTO categoria) {
        Categoria nuevaCategoria = categoriaService.create(categoria.getNombre());
        return ResponseEntity.status(201).body(nuevaCategoria);
    }


    @PutMapping("/replace")
    public ResponseEntity<Void> replaceCategoria(@RequestBody CategoriaInputDTO vieja, @RequestBody CategoriaInputDTO nueva) {
        categoriaService.replaceCategoria(vieja, nueva);

        return ResponseEntity.status(204).build();
    }


}

