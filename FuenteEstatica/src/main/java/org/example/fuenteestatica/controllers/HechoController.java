package org.example.fuenteestatica.controllers;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.example.fuenteestatica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/hechos")
public class HechoController {

    @Autowired
    private IFuenteEstaticaService fuenteEstaticaService;

    @Autowired
    private IHechoService hechoService;

    @GetMapping
    public ResponseEntity<List<HechoOutputDTO>> getAllHechos() {
        List<HechoOutputDTO> lista = hechoService.findAll();
        return ResponseEntity.ok(lista);
    }
}