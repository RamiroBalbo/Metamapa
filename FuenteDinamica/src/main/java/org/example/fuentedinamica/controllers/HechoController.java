package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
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

    @PutMapping("/{contribuyenteId}")
    public HechoOutputDTO createHecho(@PathVariable UUID contribuyenteId, @RequestBody HechoInputDTO dto) throws Exception {
        return this.hechoService.create(contribuyenteId, dto);
    }

    @GetMapping("/{contribuyenteId}")
    public List<HechoOutputDTO> getMisHechos(@PathVariable UUID contribuyenteId){
        return this.hechoService.getMisHechos(contribuyenteId);
    }


    @GetMapping
    public List<HechoOutputDTO> getAllHechos() throws Exception {
        return this.hechoService.findAll();
    }
}
