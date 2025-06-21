package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.services.ISolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "http://localhost:3000")
public class SolicitudController {

    @Autowired
    private ISolicitudService solicitudService;

    @PostMapping
    public void cargarDenuncia(@RequestBody SolicitudDTO solicitud) throws Exception {
        solicitudService.cargarDenuncia(solicitud);
    }
}
