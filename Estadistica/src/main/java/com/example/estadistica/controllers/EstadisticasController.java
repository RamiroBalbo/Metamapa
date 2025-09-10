package com.example.estadistica.controllers;

import com.example.estadistica.models.dtos.input.EstadisticaInputDTO;
import com.example.estadistica.models.dtos.input.EstadisticaInputFrontDTO;
import com.example.estadistica.models.dtos.output.EstadFechaOutputDTO;
import com.example.estadistica.models.dtos.output.EstadNumOutputDTO;
import com.example.estadistica.models.dtos.output.EstadStringOutputDTO;
import com.example.estadistica.service.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticasController {

    @Autowired
    private IEstadisticaService estadisticaService;

    @GetMapping("/numericas")
    public ResponseEntity<List<EstadNumOutputDTO>> getAllNumericas() {
        List<EstadNumOutputDTO> estadisticas = estadisticaService.findAllNumericas();
        return ResponseEntity.status(200).body(estadisticas);
    }

    @GetMapping("/string")
    public ResponseEntity<List<EstadStringOutputDTO>> getAllStrings() {
        List<EstadStringOutputDTO> estadisticas = estadisticaService.findAllStrings();
        return ResponseEntity.status(200).body(estadisticas);
    }

    @GetMapping("/fecha")
    public ResponseEntity<List<EstadFechaOutputDTO>> getAllFechas() {
        List<EstadFechaOutputDTO> estadisticas = estadisticaService.findAllFechas();
        return ResponseEntity.status(200).body(estadisticas);
    }

    @GetMapping("/numerica/{id}")
    public ResponseEntity<EstadNumOutputDTO> getNumericaById(@PathVariable Long id) {
        EstadNumOutputDTO estadistica = estadisticaService.findNumericaById(id);
        return ResponseEntity.status(200).body(estadistica);
    }

    @GetMapping("/string/{id}")
    public ResponseEntity<EstadStringOutputDTO> getStringById(@PathVariable Long id) {
        EstadStringOutputDTO estadistica = estadisticaService.findStringById(id);
        return ResponseEntity.status(200).body(estadistica);
    }

    @GetMapping("/fecha/{id}")
    public ResponseEntity<EstadFechaOutputDTO> getFechaById(@PathVariable Long id) {
        EstadFechaOutputDTO estadistica = estadisticaService.findFechaById(id);
        return ResponseEntity.status(200).body(estadistica);
    }

    @PostMapping
    public ResponseEntity<Void> ActualizarEstadistica(@RequestBody EstadisticaInputFrontDTO dto) {
        estadisticaService.actualizarEstadistica(dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{tipo}/{id}")
    public ResponseEntity<Void> deleteEstadistica(@PathVariable Long id, @PathVariable String tipo) {
        estadisticaService.deleteEstadistica(id, tipo);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/estadistica")
    public ResponseEntity<Void> recibirEstadisticas(@RequestBody List<EstadisticaInputDTO> estadisticas) {
        estadisticaService.guardarEstadisticas(estadisticas);
        return ResponseEntity.ok().build();
    }
}
