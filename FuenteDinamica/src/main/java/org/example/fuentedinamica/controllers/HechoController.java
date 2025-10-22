package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.PageResponseDTO;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechos")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    //TODO: Falta editarHecho

    @PostMapping("/{contribuyenteId}")
    public ResponseEntity<UUID> createHecho(@PathVariable UUID contribuyenteId, @RequestBody HechoInputDTO dto) throws Exception {
        UUID idHechoCreado = hechoService.create(dto);

        return new ResponseEntity<>(idHechoCreado, HttpStatus.CREATED);
    }

    @GetMapping("/{contribuyenteId}")
    public PageResponseDTO<HechoOutputDTO> getMisHechos(@PathVariable UUID contribuyenteId,@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size){
        Page<HechoOutputDTO> hechos = hechoService.getMisHechos(contribuyenteId,page,size);
        return PageResponseDTO.fromPage(hechos);
    }


    @GetMapping
    public List<HechoOutputDTO> getAllHechos() throws Exception {
        return this.hechoService.findAll();
    }
}
