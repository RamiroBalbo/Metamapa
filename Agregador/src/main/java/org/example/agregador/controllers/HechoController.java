package org.example.agregador.controllers;


import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechos")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @GetMapping()
    public List<HechoOutputDTO> getAllHechos() {
        return hechoService.findAll();
    }

    @PostMapping("/{id}")
    public HechoOutputDTO updateHechos(
            @PathVariable UUID id,
            @RequestParam UUID personaId,
            @RequestBody HechoInputDTO hecho) {
        return hechoService.update(id, personaId, hecho);
    }

    @GetMapping("/{id}")
    public HechoOutputDTO getHechosById(@PathVariable UUID id) {
        return hechoService.findById(id);
    }

    @GetMapping("/search")
    public List<HechoOutputDTO> searchHechos(@RequestParam String query) { return hechoService.buscarPorTexto(query); }
}
