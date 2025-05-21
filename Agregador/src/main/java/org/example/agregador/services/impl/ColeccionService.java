package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.coleccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ColeccionService {

    @Autowired
    private IColeccionesRepository coleccionRepository;

    public coleccionOutputDTO findById(UUID id){
        return coleccionOutputDTO(coleccionRepository.findById(id));
    }

    public List<coleccionOutputDTO> findAll(){
        return coleccionRepository.findAll().stream().map(this::coleccionOutputDTO).toList();
    }


    private coleccionOutputDTO coleccionOutputDTO(Coleccion coleccion){
        coleccionOutputDTO coleccionOutputDTO = new coleccionOutputDTO();
        coleccionOutputDTO.setIdColeccion(coleccion.getIdColeccion());
        coleccionOutputDTO.setDescripcionColeccion(coleccion.getDescripcion());
        coleccionOutputDTO.setTituloColeccion(coleccion.getTitulo());
        coleccionOutputDTO.setHechos(listHechoOutputDTO(coleccion.getHechos())); //TODO:esto pasa porque tenemos tipos distintos, habria que unificar

        return coleccionOutputDTO;
    }

    private List<HechoOutputDTO> listHechoOutputDTO(List<Hecho> hechos){
        return hechos.stream().map(this::hechoOutputDTO).toList();
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        HechoOutputDTO hechoOutputDTO = new HechoOutputDTO();
        hechoOutputDTO.setId(hecho.getId());
        hechoOutputDTO.setTitulo(hecho.getTitulo());
        hechoOutputDTO.setDescripcion(hecho.getDescripcion());
        hechoOutputDTO.setCategoria(hecho.getCategoria());
        hechoOutputDTO.setFechaDeCarga(hecho.getFechaDeCarga());
        hechoOutputDTO.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        hechoOutputDTO.setLat(hecho.getLat());
        hechoOutputDTO.setLon(hecho.getLon());
        hechoOutputDTO.setOrigen(hecho.getOrigen());

        return hechoOutputDTO;
    } //TODO: codigo repetido con HechoService, considerar pasar logica a otro lado(dentro del hecho?)
}
