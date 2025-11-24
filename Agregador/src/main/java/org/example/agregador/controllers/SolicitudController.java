package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.services.ISolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/solicitudes")
public class SolicitudController {

    @Autowired
    private ISolicitudService solicitudService;

    @PostMapping("/nueva") //TODO: revisar nombres
    @Tag(name = "public")
    public void cargarDenuncia(@RequestBody SolicitudInputDTO solicitud) throws Exception {
        solicitudService.cargarDenuncia(solicitud);
    }

    @GetMapping("/{solicitudId}")
    @Tag(name = "public")
    public SolicitudOutputDTO getSolicitud(@PathVariable UUID solicitudId){
        return solicitudService.getSolicitud(solicitudId);
    }

    @GetMapping
    public List<SolicitudOutputDTO> getSolicitudes(){
        return solicitudService.getAllSolicitudes();
    }


    @GetMapping("/porEstado")
    public List<SolicitudOutputDTO> getPendientes(@RequestParam Estado estado){
        return solicitudService.solicitudesEstado(estado);
    }

    @PutMapping("/{solicitudId}")
    public void cambioSolicitud(@PathVariable UUID solicitudId, @RequestBody Estado solicitud){
        solicitudService.realizarCambioSobreSolicitud(solicitudId,solicitud);
    }

}
