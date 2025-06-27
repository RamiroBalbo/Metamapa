package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechos")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @PostMapping
    public HechoOutputDTO createHecho(@RequestParam UUID contribuyenteId, @RequestBody HechoInputDTO dto) throws Exception {
        return this.hechoService.create(contribuyenteId, dto);
    }

    @GetMapping
    public List<HechoOutputDTO> getAllHechos() throws Exception {
        return this.hechoService.findAll();
    }

    @PatchMapping("/{id}")
    public HechoOutputDTO updateHecho(@PathVariable UUID hechoId, @RequestParam UUID contribuyenteId, @RequestBody HechoInputDTO dto) throws Exception {
        return this.hechoService.update(hechoId, contribuyenteId, dto);
    }
}
