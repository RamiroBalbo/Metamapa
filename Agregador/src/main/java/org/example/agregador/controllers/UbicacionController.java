package org.example.agregador.controllers;

import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.UbicacionFijaOutputDTO;
import org.example.agregador.services.impl.UbicacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ubicaciones")
public class UbicacionController {

    private static final Logger logger = LoggerFactory.getLogger(UbicacionController.class);

    @Autowired
    private UbicacionService ubicacionService;

    @PostMapping("/fija")
    public ResponseEntity<Void> crearUbicacionFija(@RequestBody UbicacionInputDTO ubicacionInputDTO) {
        logger.info("Solicitud para crear Ubicación Fija con coordenadas: {}, {}",
                ubicacionInputDTO.getLatitud(), ubicacionInputDTO.getLongitud());
        ubicacionService.crearUbicacionFija(ubicacionInputDTO);
        logger.info("Ubicación Fija creada correctamente.");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/fija")
    public ResponseEntity<List<UbicacionFijaOutputDTO>> getAllUbicacionesFijas() {
        logger.info("Solicitud para obtener todas las Ubicaciones Fijas.");
        List<UbicacionFijaOutputDTO> ubicaciones = ubicacionService.findAllUbicacionesFijas();
        logger.info("Se recuperaron {} Ubicaciones Fijas.", ubicaciones.size());
        return ResponseEntity.ok().body(ubicaciones);
    }

    @GetMapping("/provincias")
    public List<String> getProvincias() {
        logger.info("Solicitud para obtener el listado de Provincias.");
        List<String> provincias = ubicacionService.getProvincias();
        logger.info("Se recuperaron {} Provincias.", provincias.size());
        return provincias;
    }

    @GetMapping("/provincia/municipios")
    public List<String> getMunicipios(@RequestParam String provincia) {
        logger.info("Solicitud para obtener Municipios para la Provincia: '{}'", provincia);
        List<String> municipios = ubicacionService.getMunicipiosByProvincia(provincia);
        logger.info("Se recuperaron {} Municipios para la Provincia: '{}'", municipios.size(), provincia);
        return municipios;
    }

    @GetMapping("/municipio/ciudades")
    public List<String> getCiudades(@RequestParam String municipio) {
        logger.info("Solicitud para obtener Ciudades para el Municipio: '{}'", municipio);
        List<String> ciudades = ubicacionService.getCiudadesByMunicipio(municipio);
        logger.info("Se recuperaron {} Ciudades para el Municipio: '{}'", ciudades.size(), municipio);
        return ciudades;
    }
}