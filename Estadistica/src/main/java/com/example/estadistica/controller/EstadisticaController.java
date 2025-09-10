package com.example.estadistica.controller;

import org.example.utils.CsvExporter.CsvExporter;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

@RestController
@RequestMapping("/estadistica")
public class EstadisticaController {

    @PostMapping
    public ResponseEntity<Void> recibirEstadisticas(@RequestBody List<EstadisticaInputDTO> estadisticas) {
        estadisticaService.exportar(estadisticas);
        return ResponseEntity.ok().build();
    }
}
