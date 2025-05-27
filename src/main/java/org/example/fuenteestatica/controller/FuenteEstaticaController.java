package org.example.fuenteestatica.controller;

import org.example.fuenteestatica.models.dtos.output.HechoOutput;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class FuenteEstaticaController {

    private IFuenteEstaticaService fuenteEstaticaService;

    public FuenteEstaticaController(IFuenteEstaticaService fuenteEstaticaService) {
        this.fuenteEstaticaService=fuenteEstaticaService;
    }

    @GetMapping
    public List<HechoOutput> findAll(){
        return fuenteEstaticaService.findAll();
    }

}
