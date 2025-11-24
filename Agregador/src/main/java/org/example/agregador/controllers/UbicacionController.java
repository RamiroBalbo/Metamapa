package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.UbicacionFijaOutputDTO;
import org.example.agregador.services.impl.UbicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ubicaciones")
public class UbicacionController {

    @Autowired
    private UbicacionService ubicacionService;

    @PostMapping("/fija")
    public ResponseEntity<Void> crearUbicacionFija(@RequestBody UbicacionInputDTO ubicacionInputDTO) {
        ubicacionService.crearUbicacionFija(ubicacionInputDTO);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/fija")
    public ResponseEntity<List<UbicacionFijaOutputDTO>> getAllUbicacionesFijas() {
        List<UbicacionFijaOutputDTO> ubicaciones = ubicacionService.findAllUbicacionesFijas();
        return ResponseEntity.ok().body(ubicaciones);
    }

    @GetMapping("/provincias")
    public List<String> getProvincias() {
        return ubicacionService.getProvincias();
    }

    @GetMapping("/provincia/municipios")
    public List<String> getMunicipios(@RequestParam String provincia) {
        return ubicacionService.getMunicipiosByProvincia(provincia);
    }

    @GetMapping("/municipio/ciudades")
    public List<String> getCiudades(@RequestParam String municipio) {
        return ubicacionService.getCiudadesByMunicipio(municipio);
    }
}
