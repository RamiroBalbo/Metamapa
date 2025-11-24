package org.example.agregador.controllers;

import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.*;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.*;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.modelmapper.ModelMapper;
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
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Controller
public class ColeccionGraphController {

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
        return coleccionService.findAll(page, size, titulo);
    }

    @QueryMapping
    public List<ColeccionOutputDTO> coleccionesDestacadas() {
        return coleccionService.getDestacadas();
    }

    @QueryMapping
    public ColeccionOutputDTO coleccion(@Argument UUID id) {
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
            ZonedDateTime fInicio = (fechaInicio != null && !fechaInicio.isBlank()) ? ZonedDateTime.parse(fechaInicio) : null;
            ZonedDateTime fFin = (fechaFin != null && !fechaFin.isBlank()) ? ZonedDateTime.parse(fechaFin) : null;
            filtros.add(factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_FECHAS_DE_ACONTECIMIENTO, new CriterioFechaDTO(fInicio, fFin)));
        }


        return coleccionService.navegacionUnificada(coleccionId, tipoConsenso, filtros, page, size);
    }

    @SchemaMapping(typeName = "ColeccionOutputDTO", field = "hechos")
    public Page<HechoOutputDTO> hechos(
            ColeccionOutputDTO coleccion,
            @Argument int page,
            @Argument int size
    ) {
        UUID coleccionId = coleccion.getIdColeccion();

        Pageable pageable = PageRequest.of(page, size);

        Page<Hecho> paginaDeHechos = hechoRepository.findByColeccionId(coleccionId, pageable);

        return paginaDeHechos.map(HechoOutputDTO::fromEntity);
    }
}