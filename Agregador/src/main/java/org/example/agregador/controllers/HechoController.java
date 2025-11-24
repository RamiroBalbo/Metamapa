package org.example.agregador.controllers;

import org.example.agregador.models.dtos.CambioDeHechoDTO;
import org.example.agregador.models.dtos.PageResponseDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import org.example.agregador.services.IHechoService;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hechos")
public class HechoController {
    @Autowired
    private IHechoService hechoService;

    @GetMapping()
    public List<HechoOutputDTO> getAllHechos() {
        return hechoService.findAll();
    }

    @PutMapping("/{id}")
    public HechoOutputDTO updateHechos(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestBody HechoInputDTO hecho) {
        return hechoService.update(id, userId, hecho);
    }

    @GetMapping("/{id}")
    public HechoOutputDTO getHechosById(@PathVariable UUID id) {
        return hechoService.findById(id);
    }

    @GetMapping("/search")
    public List<HechoOutputDTO> searchHechos(@RequestParam String query) { return hechoService.buscarPorTexto(query); }

    @GetMapping("/coleccion /{coleccionId}")
    public ResponseEntity<List<HechoOutputDTO>> getAllHechosFromColeccion(@PathVariable UUID coleccionId) {
        List<HechoOutputDTO> data = hechoService.getAllHechosFromColeccion(coleccionId);
        return ResponseEntity.status(200).body(data);
    }

    @DeleteMapping("/{id}")
    public void eliminarHecho(@PathVariable UUID id) {
        hechoService.eliminarHecho(id);
    }

    @GetMapping(value = "/hechosMapa", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDTO<HechoMapaDTO>> getHechosMapaPaginados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponseDTO<HechoMapaDTO> result = hechoService.getHechosMapaPaginados(page, size);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

    @PutMapping("/realizarCambio")
    public void realizarCambioSobreHecho(@RequestBody CambioDeHechoDTO cambio){
        hechoService.realizarCambioSobreHecho(cambio);
    }

    @GetMapping("/paginados")
    public PageResponseDTO<HechoOutputDTO> hechosPaginados(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size){
        Page<HechoOutputDTO> resultado = hechoService.obtenerHechosPaginados(page,size);
        return PageResponseDTO.fromPage(resultado);
    }

    @GetMapping("/historial/{contribuyenteId}")
    public PageResponseDTO<HechoOutputDTO> getMisHechos(@PathVariable UUID contribuyenteId,@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size){
        Page<HechoOutputDTO> hechos = hechoService.getMisHechos(contribuyenteId,page,size);
        return PageResponseDTO.fromPage(hechos);
    }

}
