package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;

import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @PostMapping("/{id}")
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

    @DeleteMapping("/remover") //TODO: Ver temas de nombres
    public void eliminarHecho(UUID hechoid) {
        hechoService.eliminarHecho(hechoid);
    }

    @PostMapping("/nuevoHecho") //TODO: Revisar nombres
    public HechoOutputDTO crearHecho(HechoInputDTO hecho) {
        return hechoService.crearHecho(hecho);
    }
}
