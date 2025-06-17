package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/cambiodeestado")
@CrossOrigin(origins = "http://localhost:3000")
public class CambioDeEstadoController {

    @Autowired
    private ICambiosDeEstadoService cambiosDeEstadoService;

    @PostMapping
    public void realizarCambio(@RequestBody CambioDeEstadoInputDTO cambioDTO) throws IOException {
        cambiosDeEstadoService.realizarCambio(cambioDTO);
    }

    @GetMapping("/{solicitudId}")
    public CambioDeEstadoOutputDTO revisarCambio(@PathVariable UUID solicitudId) {
        return cambiosDeEstadoService.revisarCambio(solicitudId);
    }
}
