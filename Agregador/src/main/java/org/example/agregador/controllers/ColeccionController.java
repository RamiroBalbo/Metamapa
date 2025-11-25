package org.example.agregador.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.consenso.TipoConsenso;
import org.example.agregador.models.dtos.PageResponseDTO;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioUbicacionDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.filtro.*;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.strategies.IAlgoritmoConsenso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/colecciones")
public class ColeccionController {

    private static final Logger logger = LoggerFactory.getLogger(ColeccionController.class);

    @Autowired
    private IColeccionService coleccionService;

    @Autowired
    private FactoryFiltro factoryFiltro;

    @PostMapping
    @Tag(name = "public")
    @Operation(summary = "Crear una nueva colección")
    public ColeccionOutputDTO create(@RequestBody ColeccionInputDTO coleccionInputDTO) {
        logger.info("Solicitud para crear nueva colección. Título: {}", coleccionInputDTO.getTituloColeccion());
        ColeccionOutputDTO result = coleccionService.create(coleccionInputDTO);
        logger.info("Colección creada exitosamente con ID: {}", result.getIdColeccion());
        return result;
    }

    @DeleteMapping("/{coleccionId}")
    @Tag(name = "private")
    @Operation(summary = "Borrar una coleccion")
    public void deleteColeccionById(@PathVariable UUID coleccionId) {
        logger.info("Solicitud para eliminar colección ID: {}", coleccionId);
        coleccionService.deleteColeccionById(coleccionId);
        logger.info("Colección ID: {} eliminada correctamente.", coleccionId);
    }

    @PutMapping("/{coleccionId}")
    public ResponseEntity<Void> updateColeccion(
            @PathVariable("coleccionId") UUID id,
            @RequestBody ColeccionInputDTO dto) {

        logger.info("Solicitud para actualizar colección ID: {}", id);
        coleccionService.update(id, dto);
        logger.info("Colección ID: {} actualizada correctamente.", id);
        return ResponseEntity.noContent().build();
    }

    /*
    @GetMapping
    @Tag(name = "public")
    @Operation(summary = "Obtener todas las colecciones disponibles")
    public PageResponseDTO<ColeccionOutputDTO> getAllColecciones(@RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "10") int size,
                                                                 @RequestParam(required = false) String titulo) {
        Page<ColeccionOutputDTO> colecciones  = coleccionService.findAll(page, size, titulo);
        return PageResponseDTO.fromPage(colecciones);
    }


    @GetMapping("/{coleccionId}")
    @Tag(name = "public")
    @Operation(summary = "Obtener detalles de una colección por su ID")
    public ColeccionOutputDTO getColeccionById(@PathVariable UUID coleccionId) {
        return coleccionService.findById(coleccionId);
    }
     */

    @PostMapping("/{coleccionId}/{hechoId}")
    @Tag(name = "public")
    @Operation(summary = "Agregar un hecho a una colección por IDs")
    public void addHechoToColeccion(@PathVariable UUID hechoId, @PathVariable UUID coleccionId) {
        logger.info("Solicitud para agregar Hecho ID: {} a Colección ID: {}", hechoId, coleccionId);
        coleccionService.addHechoToColeccionById(hechoId, coleccionId);
        logger.info("Hecho agregado a la colección correctamente.");
    }

    @PostMapping("/{coleccionId}/criterio")
    @Tag(name = "private")
    @Operation(summary = "Agregar criterio a una colección y recargarla")
    public void addCriterioCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                 @RequestBody CriterioDTO criterioDTO)
    {
        logger.info("Agregando criterio {} a Colección ID: {}", criterioDTO.getTipoFiltro(), coleccionId);
        coleccionService.addFiltroAndReload(coleccionId, factoryFiltro.crearFiltro(criterioDTO.getTipoFiltro(), criterioDTO));
        logger.info("Criterio agregado y colección recargada correctamente.");
    }

    //TODO: Endpoint que devuelve Filtros disponibles

    @DeleteMapping("/{coleccionId}/Criterio")
    @Tag(name = "private")
    @Operation(summary = "Eliminar critero a una colección y recargarla")
    public ResponseEntity<Void> deleteCriterioDePertenencia(@PathVariable UUID coleccionId,
                                                            @RequestBody CriterioDTO criterioDTO)
    {
        logger.info("Eliminando criterio {} de Colección ID: {}", criterioDTO.getTipoFiltro(), coleccionId);
        coleccionService.deleteFiltroAndReload(coleccionId, factoryFiltro.crearFiltro(criterioDTO.getTipoFiltro(), criterioDTO));
        logger.info("Criterio eliminado y colección recargada correctamente.");
        return ResponseEntity.status(204).build();
    }


    /*
    @GetMapping("/{coleccionId}/filtrada")
    @Tag(name = "public")
    @Operation(summary = "Navega una colección, aplicando opcionalmente filtros sobre una base curada o irrestricta.")
    public PageResponseDTO<HechoOutputDTO> navegacionUnificada(
            @PathVariable UUID coleccionId,
            @RequestParam(defaultValue = "Irrestricta") String tipoConsenso,

            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String origen,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String municipio,
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeInicioDelAcontecimiento,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeFinDelAcontecimiento,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        List<Filtro> filtros = new ArrayList<>();

        if (titulo != null && !titulo.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_TITULO, new CriterioStringDTO(titulo)));
        }
        if (origen != null && !origen.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ORIGEN, new CriterioStringDTO(origen)));
        }
        if (categoria != null && !categoria.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, new CriterioStringDTO(categoria)));
        }
        if(provincia != null && !provincia.isBlank()){

            CriterioUbicacionDTO dto = new CriterioUbicacionDTO();
            dto.setProvincia(provincia);

            if(municipio != null && !municipio.isBlank()){
                dto.setMunicipio(municipio);
            }

            if (ciudad != null && !ciudad.isBlank()){
                dto.setCiudad(ciudad);
            }


            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_UBICACION, dto));
        }
        if (fechaDeInicioDelAcontecimiento != null || fechaDeFinDelAcontecimiento != null) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, new CriterioFechaDTO(fechaDeInicioDelAcontecimiento, fechaDeFinDelAcontecimiento)));
        }

        Page<HechoOutputDTO> hechos = coleccionService.navegacionUnificada(coleccionId, tipoConsenso, filtros, page, size);
        return PageResponseDTO.fromPage(hechos);
    }

     */

    @PutMapping("/{coleccionId}/algoritmo")
    public ColeccionOutputDTO configurarAlgoritmoConsenso(@PathVariable UUID coleccionId, @RequestParam AlgoritmoDeConsenso algoritmo){
        logger.info("Configurando algoritmo de consenso '{}' para Colección ID: {}", algoritmo, coleccionId);
        ColeccionOutputDTO result = coleccionService.configurarAlgoritmoConsenso(coleccionId, algoritmo);
        logger.info("Algoritmo configurado exitosamente.");
        return result;
    }

    /*
    @GetMapping("/destacadas")
    public List<ColeccionOutputDTO> getDestacadas(){

        return coleccionService.getDestacadas();
    }

     */
}
