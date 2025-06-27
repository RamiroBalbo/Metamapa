package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.SneakyThrows;
import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/EstadoSolicitud")
public class CambioDeEstadoController {

    @Autowired
    private ICambiosDeEstadoService cambiosDeEstadoService;

    @PostMapping
    @Tag(name = "private")
    public void realizarCambio(@RequestBody CambioDeEstadoInputDTO cambioDTO) throws IOException {
        cambiosDeEstadoService.realizarCambio(cambioDTO);
    }

    @GetMapping("/{EstadoSolicitudId}")
    @Tag(name = "private")
    public CambioDeEstadoOutputDTO revisarCambio(@PathVariable UUID EstadoSolicitudId) {
        return cambiosDeEstadoService.revisarCambio(EstadoSolicitudId);
    }
}
