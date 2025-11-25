package org.example.fuentedinamica.controllers;

import org.example.fuentedinamica.models.dtos.PageResponseDTO;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.services.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(HechoController.class);

    @PostMapping("/{contribuyenteId}")
    public ResponseEntity<UUID> createHecho(@PathVariable UUID contribuyenteId, @RequestBody HechoInputDTO dto) throws Exception {
        logger.info("Recibida solicitud POST para la creacion de un hecho dinamico por Contribuyente ID: {}", contribuyenteId);
        UUID idHechoCreado = hechoService.create(dto);
        logger.info("Hecho creado exitosamente, ID: {}", idHechoCreado);
        return new ResponseEntity<>(idHechoCreado, HttpStatus.CREATED);
    }

    @GetMapping
    public List<HechoOutputDTO> getAllHechos() throws Exception {
        return this.hechoService.findAll();
    }
}
