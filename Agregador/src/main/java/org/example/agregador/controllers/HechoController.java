package org.example.agregador.controllers;

import org.example.agregador.models.dtos.CambioDeHechoDTO;
import org.example.agregador.models.dtos.PageResponseDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import org.example.agregador.services.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechos")
public class HechoController {

    private static final Logger logger = LoggerFactory.getLogger(HechoController.class);

    @Autowired
    private IHechoService hechoService;

    @GetMapping()
    public List<HechoOutputDTO> getAllHechos() {
        logger.info("Solicitud para obtener todos los hechos (sin paginación)");
        return hechoService.findAll();
    }

    @PutMapping("/{id}")
    public HechoOutputDTO updateHechos(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestBody HechoInputDTO hecho) {

        logger.info("Solicitud de actualización de Hecho ID: {}. Usuario solicitante ID: {}", id, userId);
        HechoOutputDTO resultado = hechoService.update(id, userId, hecho);
        logger.info("Hecho ID: {} actualizado correctamente.", id);

        return resultado;
    }

    @GetMapping("/{id}")
    public HechoOutputDTO getHechosById(@PathVariable UUID id) {
        logger.info("Solicitud para obtener Hecho individual ID: {}", id);
        return hechoService.findById(id);
    }

    @GetMapping("/search")
    public List<HechoOutputDTO> searchHechos(@RequestParam String query) {
        logger.info("Búsqueda de hechos con query: '{}'", query);
        return hechoService.buscarPorTexto(query);
    }

    @GetMapping("/coleccion/{coleccionId}")
    public ResponseEntity<List<HechoOutputDTO>> getAllHechosFromColeccion(@PathVariable UUID coleccionId) {
        logger.info("Solicitud para obtener hechos de la Colección ID: {}", coleccionId);
        List<HechoOutputDTO> data = hechoService.getAllHechosFromColeccion(coleccionId);
        return ResponseEntity.status(200).body(data);
    }

    @DeleteMapping("/{id}")
    public void eliminarHecho(@PathVariable UUID id) {
        logger.info("Solicitud de eliminación de Hecho ID: {}", id);
        hechoService.eliminarHecho(id);
        logger.info("Hecho ID: {} eliminado correctamente.", id);
    }

    @GetMapping(value = "/hechosMapa", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDTO<HechoMapaDTO>> getHechosMapaPaginados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        logger.info("Solicitud de hechos para mapa. Pagina: {}, Tamaño: {}", page, size);
        PageResponseDTO<HechoMapaDTO> result = hechoService.getHechosMapaPaginados(page, size);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

    @PutMapping("/realizarCambio")
    public void realizarCambioSobreHecho(@RequestBody CambioDeHechoDTO cambio){
        logger.info("Solicitud de aplicación de cambio sobre Hecho ID: {}",
                cambio.getHechoId());
        hechoService.realizarCambioSobreHecho(cambio);
        logger.info("Cambio aplicado correctamente sobre Hecho ID: {}", cambio.getHechoId());
    }

    @GetMapping("/paginados")
    public PageResponseDTO<HechoOutputDTO> hechosPaginados(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size){
        logger.info("Solicitud de hechos paginados. Pagina: {}, Tamaño: {}", page, size);
        Page<HechoOutputDTO> resultado = hechoService.obtenerHechosPaginados(page,size);
        return PageResponseDTO.fromPage(resultado);
    }

    @GetMapping("/historial/{contribuyenteId}")
    public PageResponseDTO<HechoOutputDTO> getMisHechos(@PathVariable UUID contribuyenteId,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size){
        logger.info("Solicitud de historial de hechos para Contribuyente ID: {}. Pagina: {}", contribuyenteId, page);
        Page<HechoOutputDTO> hechos = hechoService.getMisHechos(contribuyenteId,page,size);
        return PageResponseDTO.fromPage(hechos);
    }

}