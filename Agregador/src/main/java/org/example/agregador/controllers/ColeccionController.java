package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.example.agregador.models.consenso.TipoConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.*;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.strategies.IAlgoritmoConsenso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/colecciones")
public class ColeccionController {

    @Autowired
    private IColeccionService coleccionService;

    @PutMapping
    @Tag(name = "private")
    @Operation(summary = "Crear una nueva colección")
    public ColeccionOutputDTO create(@RequestBody ColeccionInputDTO coleccionInputDTO) {
        return coleccionService.create(coleccionInputDTO);
    }

    @DeleteMapping("/{coleccionId}")
    @Tag(name = "private")
    @Operation(summary = "Borrar una coleccion")
    public void deleteColeccionById(@PathVariable UUID coleccionId) {
        coleccionService.deleteColeccionById(coleccionId);
    }

    @PostMapping("/{coleccionId}")
    public ResponseEntity<Void> updateColeccion(
            @PathVariable("coleccionId") UUID id,
            @RequestBody ColeccionInputDTO dto) {

        coleccionService.update(id, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/colecciones")
    @Tag(name = "public")
    @Operation(summary = "Obtener todas las colecciones disponibles")
    public List<ColeccionOutputDTO> getAllColecciones() {
        return coleccionService.findAll();
    }

    @GetMapping("/{coleccionId}")
    @Tag(name = "public")
    @Operation(summary = "Obtener detalles de una colección por su ID")
    public ColeccionOutputDTO getColeccionById(@PathVariable UUID coleccionId) {
        return coleccionService.findById(coleccionId);
    }

    @PostMapping("/{coleccionId}/{hechoId}")
    @Tag(name = "public")
    @Operation(summary = "Agregar un hecho a una colección por IDs")
    public void addHechoToColeccion(@PathVariable UUID hechoId, @PathVariable UUID coleccionId) {
        coleccionService.addHechoToColeccionById(hechoId, coleccionId);
    }

    @PostMapping("/{coleccionId}/criterio")
    @Tag(name = "private")
    @Operation(summary = "Agregar criterio a una colección y recargarla")
    public void addCriterioCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                 @RequestBody CriterioDTO criterioDTO)
    {
        coleccionService.addFiltroAndReload(coleccionId, FactoryFiltro.crearFiltro(criterioDTO.getTipoFiltro(), criterioDTO));
    }

    //TODO: Endpoint que devuelve Filtros disponibles

    @DeleteMapping("/{coleccionId}/Criterio")
    @Tag(name = "private")
    @Operation(summary = "Eliminar critero a una colección y recargarla")
    public ResponseEntity<Void> deleteCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                            @RequestBody CriterioDTO criterioDTO)
    {
        coleccionService.deleteFiltroAndReload(coleccionId, FactoryFiltro.crearFiltro(criterioDTO.getTipoFiltro(), criterioDTO));
        return ResponseEntity.status(204).build();
    }

    @GetMapping("/{coleccionId}/hechosFiltrados")
    @Tag (name="public")
    @Operation(summary="Obtener los hechos ,consensuados o no, segun lo que se elija")
    public List<HechoOutputDTO> navegacion(@PathVariable UUID coleccionId,@RequestParam TipoConsenso tipoConsenso){
        return switch (tipoConsenso) {
            case Curada -> coleccionService.navegacionCurada(coleccionId);
            case Irrestricta -> coleccionService.navegacionIrrestricta(coleccionId);
            default -> throw new RuntimeException("Argumento invalido");
        };
    }

    @GetMapping("/{coleccionId}/navegacionFiltrada")
    @Tag(name = "public")
    @Operation(summary = "Obtener hechos filtrados de una colección")
    public List<HechoOutputDTO> navegacionFiltrada(@PathVariable UUID coleccionId,
                                                   @RequestParam(required = false) String titulo,
                                                   @RequestParam(required = false) String origen,
                                                   @RequestParam(required = false) String categoria,
                                                   @RequestParam(required = false) String etiqueta,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeInicioDelAcontecimiento,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeFinDelAcontecimiento

    ) {
        List<Filtro> filtros = Stream.of(
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_TITULO, new CriterioStringDTO(titulo)),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ORIGEN, new CriterioStringDTO(origen)),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, new CriterioStringDTO(categoria)),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ETIQUETA, new CriterioStringDTO(etiqueta)),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHA, new CriterioFechaDTO(fechaDeInicioDelAcontecimiento, fechaDeFinDelAcontecimiento))
        ).filter(Objects::nonNull) // filtra los null
                .collect(Collectors.toList());
        return coleccionService.navegacionFiltrada(coleccionId, filtros);
    }

    @PostMapping("/{coleccionId}/algortimo")
    public ColeccionOutputDTO configurarAlgoritmoConsenso(@PathVariable UUID coleccionId, @RequestParam IAlgoritmoConsenso algoritmo){
        return coleccionService.configurarAlgoritmoConsenso(coleccionId,algoritmo);
    }
}
