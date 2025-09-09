package org.example.fuentedinamica.controllers;


import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.services.ICategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private ICategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<String> createCategoria(@RequestBody String titulo) throws Exception {
        this.categoriaService.create(titulo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
