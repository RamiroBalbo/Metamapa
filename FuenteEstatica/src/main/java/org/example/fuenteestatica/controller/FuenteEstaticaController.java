package org.example.fuenteestatica.controller;

import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fuenteEstatica/hechos")
@CrossOrigin(origins = "http://localhost:4000")
public class FuenteEstaticaController {

    @Autowired
    private IFuenteEstaticaService fuenteEstaticaService;

    public FuenteEstaticaController(IFuenteEstaticaService fuenteEstaticaService) {
        this.fuenteEstaticaService = fuenteEstaticaService;
    }

    @GetMapping
    public List<HechoOutputDTO> findAll() {
        return fuenteEstaticaService.findAll();
    }

}