package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fuenteDinamica/hechos")
@CrossOrigin(origins = "http://localhost:4000")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @PostMapping
    public HechoOutputDTO createHecho(@RequestBody HechoInputDTO dto) throws Exception {
        return this.hechoService.create(dto);
    }

    @GetMapping
    public List<HechoOutputDTO> getAllHechos() throws Exception {
        return this.hechoService.findAll();
    }

    @PatchMapping("/{id}")
    public HechoOutputDTO updateHecho(@PathVariable UUID id, @RequestBody HechoInputDTO dto) throws Exception {
        return this.hechoService.update(id, dto);
    }
}
