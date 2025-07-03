package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.filtro.*;
import org.example.agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/colecciones")
public class ColeccionController {

    @Autowired
    private IColeccionService coleccionService;

    @PostMapping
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

    @GetMapping()
    @Tag(name = "public")
    @Operation(summary = "Obtener todas las colecciones disponibles")
    public List<ColeccionOutputDTO> getAllColecciones() {
        return coleccionService.findAll();
    }

    @GetMapping("/{coleccionId}/hechos")
    @Tag(name = "public")
    @Operation(summary = "Listar todos los hechos de una colección específica")
    public ResponseEntity<List<HechoOutputDTO>> getAllHechosFromColeccion(@PathVariable UUID coleccionId) {
        List<HechoOutputDTO> data = coleccionService.getAllHechosFromColeccion(coleccionId);
        return ResponseEntity.status(200).body(data);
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

    @PostMapping("/{coleccionId}/Criterio")
    @Tag(name = "private")
    @Operation(summary = "Agregar criterio a una colección y recargarla")
    public void addCriterioCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                 @RequestBody FiltroRequestDTO filtroRequestDTO)
    {
        coleccionService.addFiltroAndReload(coleccionId, FactoryFiltro.crearFiltro(filtroRequestDTO.getTipoFiltro(),
                filtroRequestDTO.getDto()));
    }

    //TODO: Endpoint que devuelve Filtros disponibles

    @DeleteMapping("/{coleccionId}/Criterio")
    @Tag(name = "private")
    @Operation(summary = "Eliminar critero a una colección y recargarla")
    public ResponseEntity<Void> deleteCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                            @RequestBody FiltroRequestDTO filtroRequestDTO)
    {
        coleccionService.deleteFiltroAndReload(coleccionId, FactoryFiltro.crearFiltro(filtroRequestDTO.getTipoFiltro(),
                                                                                      filtroRequestDTO.getDto()));
        return ResponseEntity.status(204).build();
    }

    @GetMapping("/{coleccionId}/navegacionCurada")
    @Tag(name = "public")
    @Operation(summary = "Obtener hechos consensuados de una colección")
    public List<HechoOutputDTO> navegacionCurada(@PathVariable UUID coleccionId){
        return coleccionService.navegacionCurada(coleccionId);
    }

    @GetMapping("/{coleccionId}/navegacionIrrestricta")
    @Tag(name = "public")
    @Operation(summary = "Obtener todos los hechos de una colección")
    public List<HechoOutputDTO> navegacionIrrestricta(@PathVariable UUID coleccionId){
        return coleccionService.navegacionIrrestricta(coleccionId);
    }

    @GetMapping("/{coleccionId}/navegacionFiltrada")
    @Tag(name = "public")
    @Operation(summary = "Obtener hechos filtrados de una colección")
    public List<HechoOutputDTO> navegacionFiltrada(@PathVariable UUID coleccionId,
                                                   @RequestParam(required = false) String titulo,
                                                   @RequestParam(required = false) Origen origen,
                                                   @RequestParam(required = false) String categoria,
                                                   @RequestParam(required = false) String etiqueta,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDeAcontecimiento
    ) {
        List<Filtro> filtros = Stream.of(
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_TITULO, titulo),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ORIGEN, origen),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, categoria),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ETIQUETA, etiqueta),
                FactoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHA, fechaDeAcontecimiento)
        ).filter(Objects::nonNull) // filtra los null
                .collect(Collectors.toList());;
        return coleccionService.navegacionFiltrada(coleccionId, filtros);
    }

    @PutMapping("/{coleccionId}/algoritmo")
    @Tag(name = "private")
    @Operation(summary = "Modificar el algoritmo de consenso de una colección")
    public ResponseEntity<Void> modificarAlgoritmoDeConsenso(@PathVariable UUID coleccionId,
                                                             @RequestParam(value = "algoritmo") AlgoritmoDeConsenso algoritmo){
        coleccionService.modificarAlgoritmoDeConsenso(coleccionId,algoritmo);
        return ResponseEntity.ok().build();
    }
}
