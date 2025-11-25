package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.CategoriaDTO;
import org.example.agregador.models.dtos.inputDTOs.CategoriaInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CategoriaOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.services.impl.CategoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaController.class);

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaOutputDTO>> getAllCategorias() {
        logger.info("Solicitud para obtener todas las categorías.");
        List<CategoriaOutputDTO> categorias = categoriaService.findAll();
        logger.info("Se recuperaron {} categorías.", categorias.size());
        return ResponseEntity.status(200).body(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaOutputDTO> getCategoriaById(@PathVariable UUID id) {
        logger.info("Solicitud para obtener Categoría individual ID: {}", id);
        CategoriaOutputDTO categoria = categoriaService.findById(id);
        logger.info("Categoría ID: {} obtenida correctamente.", id);
        return ResponseEntity.status(200).body(categoria);
    }

    @PostMapping
    public ResponseEntity<?> createCategoria(@RequestBody CategoriaDTO categoria) {
        logger.info("Solicitud para crear nueva Categoría con nombre: '{}'", categoria.getNombre());
        Categoria nuevaCategoria = categoriaService.create(categoria.getNombre());
        logger.info("Categoría '{}' (ID: {}) creada correctamente.", nuevaCategoria.getNombre(), nuevaCategoria.getId());
        return ResponseEntity.status(201).body(nuevaCategoria);
    }


    @PutMapping("/replace")
    public ResponseEntity<Void> replaceCategoria(@RequestBody CategoriaInputDTO vieja, @RequestBody CategoriaInputDTO nueva) {
        logger.info("Solicitud para reemplazar la Categoría '{}' por la Categoría '{}'.",
                vieja.getNombre(), nueva.getNombre());
        categoriaService.replaceCategoria(vieja, nueva);
        logger.info("Reemplazo de Categoría completado. '{}' reemplazada por '{}'.",
                vieja.getNombre(), nueva.getNombre());
        return ResponseEntity.status(204).build();
    }


}