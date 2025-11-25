package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/estadosolicitud")
public class CambioDeEstadoController {

    private static final Logger logger = LoggerFactory.getLogger(CambioDeEstadoController.class);

    @Autowired
    private ICambiosDeEstadoService cambiosDeEstadoService;

    @PostMapping
    @Tag(name = "private")
    public void realizarCambio(@RequestBody CambioDeEstadoInputDTO cambioDTO) throws IOException {
        logger.info("Solicitud para realizar cambio de estado en Solicitud ID: {} al estado: {}",
                cambioDTO.getSolicitudId(), cambioDTO.getEstado());
        cambiosDeEstadoService.realizarCambio(cambioDTO);
        logger.info("Cambio de estado aplicado correctamente sobre Solicitud ID: {}", cambioDTO.getSolicitudId());
    }

    @GetMapping("/{EstadoSolicitudId}")
    @Tag(name = "private")
    public CambioDeEstadoOutputDTO revisarCambio(@PathVariable UUID EstadoSolicitudId) {
        logger.info("Solicitud para revisar el cambio de estado ID: {}", EstadoSolicitudId);
        CambioDeEstadoOutputDTO resultado = cambiosDeEstadoService.revisarCambio(EstadoSolicitudId);
        logger.info("Revisión de cambio de estado ID: {} completada.", EstadoSolicitudId);
        return resultado;
    }
}