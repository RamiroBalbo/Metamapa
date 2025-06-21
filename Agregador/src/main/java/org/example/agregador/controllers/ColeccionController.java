package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.FiltroPorOrigen;
import org.example.agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/colecciones")
@CrossOrigin(origins = "http://localhost:3000")
public class ColeccionController {


    @Autowired
    private IColeccionService coleccionService;

    @GetMapping("/colecciones")
    public List<ColeccionOutputDTO> getAllColecciones() {
        return coleccionService.findAll();
    }

    @GetMapping("/colecciones/{id}")
    public ColeccionOutputDTO getColeccionById(@PathVariable UUID id) {
        return coleccionService.findById(id);
    }

    @PostMapping("/{coleccionId}/hechos/{hechoId}")
    public void addHechoToColeccion(@PathVariable UUID hechoId, @PathVariable UUID coleccionId) {
        coleccionService.addHechoToColeccionById(hechoId, coleccionId);
    }

    @PostMapping
    public ColeccionOutputDTO create(@RequestBody ColeccionInputDTO coleccionInputDTO) {
        return coleccionService.create(coleccionInputDTO);
    }

    @PostMapping("/{coleccionId}/Fuente")
    public void addCriterioFuente(@PathVariable UUID coleccionId,@RequestParam Origen origen) {
        coleccionService.addFiltroAndReload(coleccionId, new FiltroPorOrigen(origen));
    }

    @DeleteMapping("/{coleccionId}/Fuente")
    public void deleteCriterioFuente(@PathVariable UUID coleccionId, @RequestParam Origen origen) {
        coleccionService.deleteFiltroAndReload(coleccionId, new FiltroPorOrigen(origen));
    }
}
