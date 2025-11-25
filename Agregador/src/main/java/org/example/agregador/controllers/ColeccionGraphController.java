package org.example.agregador.controllers;

import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.*;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.*;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class ColeccionGraphController {

    private static final Logger logger = LoggerFactory.getLogger(ColeccionGraphController.class);

    @Autowired
    private IColeccionService coleccionService;

    @Autowired
    private FactoryFiltro factoryFiltro;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @QueryMapping
    public Page<ColeccionOutputDTO> colecciones(
            @Argument int page,
            @Argument int size,
            @Argument String titulo // Opcional
    ) {
        logger.info("GraphQL Query: 'colecciones'. Page: {}, Size: {}, Titulo filtro: '{}'", page, size, titulo);
        Page<ColeccionOutputDTO> result = coleccionService.findAll(page, size, titulo);
        logger.info("Query 'colecciones' completada. Se encontraron {} elementos.", result.getTotalElements());
        return result;
    }

    @QueryMapping
    public List<ColeccionOutputDTO> coleccionesDestacadas() {
        logger.info("GraphQL Query: 'coleccionesDestacadas'.");
        List<ColeccionOutputDTO> result = coleccionService.getDestacadas();
        logger.info("Query 'coleccionesDestacadas' completada. Retornando {} colecciones.", result.size());
        return result;
    }

    @QueryMapping
    public ColeccionOutputDTO coleccion(@Argument UUID id) {
        logger.info("GraphQL Query: 'coleccion'. Buscando ID: {}", id);
        return coleccionService.findById(id);
    }

    @QueryMapping
    public Page<HechoOutputDTO> coleccionFiltrada(
            @Argument UUID coleccionId,
            @Argument String tipoConsenso,
            @Argument String titulo,
            @Argument String origen,
            @Argument String categoria,
            @Argument String provincia,
            @Argument String municipio,
            @Argument String ciudad,
            @Argument String etiqueta,
            @Argument String fechaInicio,
            @Argument String fechaFin,
            @Argument int page,
            @Argument int size
    ) {
        logger.info("GraphQL Query: 'coleccionFiltrada'. ID: {}, Consenso: {}, Page: {}", coleccionId, tipoConsenso, page);

        List<Filtro> filtros = new ArrayList<>();

        // Construcción de filtros
        if (titulo != null && !titulo.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_TITULO, new CriterioStringDTO(titulo)));
        }
        if (origen != null && !origen.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ORIGEN, new CriterioStringDTO(origen)));
        }
        if (categoria != null && !categoria.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_CATEGORIA, new CriterioStringDTO(categoria)));
        }
        if (etiqueta != null && !etiqueta.isBlank()) {
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_ETIQUETA, new CriterioStringDTO(etiqueta)));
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

        if ((fechaInicio != null && !fechaInicio.isBlank()) || (fechaFin != null && !fechaFin.isBlank())) {
            try {
                ZonedDateTime fInicio = (fechaInicio != null && !fechaInicio.isBlank()) ? ZonedDateTime.parse(fechaInicio) : null;
                ZonedDateTime fFin = (fechaFin != null && !fechaFin.isBlank()) ? ZonedDateTime.parse(fechaFin) : null;
                filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, new CriterioFechaDTO(fInicio, fFin)));
            } catch (Exception e) {
                logger.error("Error al parsear fechas en filtro: Inicio={}, Fin={}. Error: {}", fechaInicio, fechaFin, e.getMessage());
                // Podrías lanzar excepción o ignorar el filtro de fechas
            }
        }

        logger.info("Filtros construidos: {}. Ejecutando navegación unificada...", filtros.size());

        return coleccionService.navegacionUnificada(coleccionId, tipoConsenso, filtros, page, size);
    }

    @SchemaMapping(typeName = "ColeccionOutputDTO", field = "hechos")
    public Page<HechoOutputDTO> hechos(
            ColeccionOutputDTO coleccion,
            @Argument int page,
            @Argument int size
    ) {
        UUID coleccionId = coleccion.getIdColeccion();
        logger.info("GraphQL SchemaMapping: Resolviendo campo 'hechos' para Coleccion ID: {}. Page: {}, Size: {}", coleccionId, page, size);

        Pageable pageable = PageRequest.of(page, size);

        Page<Hecho> paginaDeHechos = hechoRepository.findByColeccionId(coleccionId, pageable);

        logger.info("Hechos recuperados para coleccion {}: {}", coleccionId, paginaDeHechos.getNumberOfElements());

        return paginaDeHechos.map(HechoOutputDTO::fromEntity);
    }
}