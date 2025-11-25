package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.services.ISolicitudService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/solicitudes")
public class SolicitudController {

    private static final Logger logger = LoggerFactory.getLogger(SolicitudController.class);

    @Autowired
    private ISolicitudService solicitudService;

    @PostMapping("/nueva")
    public ResponseEntity<?> cargarDenuncia(@RequestBody SolicitudInputDTO solicitud) {
        logger.info("Solicitud para crear nueva Solicitud/Denuncia.");
        try {
            solicitudService.cargarDenuncia(solicitud);
            logger.info("Nueva Solicitud creada correctamente.");
            return ResponseEntity.ok().build();

        } catch (ValidationException e) {
            logger.warn("Solicitud rechazada por validación: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (NotFoundException e) {
            logger.error("Error: Recurso no encontrado.", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            logger.error("Error interno al cargar denuncia", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno al procesar la solicitud.");
        }
    }

    @GetMapping("/{solicitudId}")
    @Tag(name = "public")
    public SolicitudOutputDTO getSolicitud(@PathVariable UUID solicitudId){
        logger.info("Solicitud para obtener Solicitud individual ID: {}", solicitudId);
        return solicitudService.getSolicitud(solicitudId);
    }

    @GetMapping
    public List<SolicitudOutputDTO> getSolicitudes(){
        logger.info("Solicitud para obtener todas las Solicitudes.");
        List<SolicitudOutputDTO> solicitudes = solicitudService.getAllSolicitudes();
        logger.info("Se recuperaron {} Solicitudes.", solicitudes.size());
        return solicitudes;
    }


    @GetMapping("/porEstado")
    public List<SolicitudOutputDTO> getPendientes(@RequestParam Estado estado){
        logger.info("Solicitud para obtener Solicitudes con Estado: {}", estado);
        List<SolicitudOutputDTO> solicitudes = solicitudService.solicitudesEstado(estado);
        logger.info("Se recuperaron {} Solicitudes para el Estado: {}", solicitudes.size(), estado);
        return solicitudes;
    }

    @PutMapping("/{solicitudId}")
    public void cambioSolicitud(@PathVariable UUID solicitudId, @RequestBody Estado nuevoEstado){
        logger.info("Solicitud para cambiar el estado de la Solicitud ID: {} al estado: {}",
                solicitudId, nuevoEstado);
        solicitudService.realizarCambioSobreSolicitud(solicitudId, nuevoEstado);
        logger.info("Cambio de estado aplicado correctamente sobre Solicitud ID: {}", solicitudId);
    }

}