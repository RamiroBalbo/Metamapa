package org.example.fuenteproxy.controller;

import org.example.fuenteproxy.models.ApiDesastreDTO;
import org.example.fuenteproxy.services.ApiService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/desastres")

public class DesastresController {
    private final ApiService apiService;

    public DesastresController(ApiService apiService){
        this.apiService = apiService;
    }

    @GetMapping
    public Mono<List<ApiDesastreDTO>> getAllDesastres(){
        return apiService.getAllDesastres();
    }

    @GetMapping("/{id}")
    public Mono<ApiDesastreDTO> getDesastreById(@PathVariable Long id){
        return apiService.getDesastreById(id);
    }
}
