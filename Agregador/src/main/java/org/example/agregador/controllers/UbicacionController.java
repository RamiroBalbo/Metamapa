package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.services.impl.UbicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ubicaciones")
public class UbicacionController {

    @Autowired
    private UbicacionService ubicacionService;

    @PostMapping("/fija")
    public ResponseEntity<Void> crearUbicacionFija(@RequestBody UbicacionInputDTO ubicacionInputDTO) {
        ubicacionService.crearUbicacionFija(ubicacionInputDTO);
        return ResponseEntity.ok().build();
    }
}
