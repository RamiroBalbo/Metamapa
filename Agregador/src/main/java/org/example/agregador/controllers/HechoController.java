package org.example.agregador.controllers;


import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hechos")
@CrossOrigin(origins = "http://localhost:3000")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @GetMapping("/hechos")
    public List<HechoOutputDTO> getAllHechos() {
        return hechoService.findAll();
    }

    @GetMapping("/hechos/{id}")
    public HechoOutputDTO getHechosById(@PathVariable UUID id) {
        return hechoService.findById(id);
    }


}
