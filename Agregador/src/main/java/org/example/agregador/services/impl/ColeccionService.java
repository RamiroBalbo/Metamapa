package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ColeccionService implements IColeccionService {

    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IHechoRepository hechoRepository;

    public ColeccionOutputDTO findById(UUID id){
        return coleccionOutputDTO(coleccionRepository.findById(id));
    }

    public List<ColeccionOutputDTO> findAll(){
        return coleccionRepository.findAll().stream().map(this::coleccionOutputDTO).toList();
    }


    private ColeccionOutputDTO coleccionOutputDTO(Coleccion coleccion){
        ColeccionOutputDTO coleccionOutputDTO = new ColeccionOutputDTO();
        coleccionOutputDTO.setIdColeccion(coleccion.getIdColeccion());
        coleccionOutputDTO.setDescripcionColeccion(coleccion.getDescripcion());
        coleccionOutputDTO.setTituloColeccion(coleccion.getTitulo());
        coleccionOutputDTO.setHechos(listHechoOutputDTO(coleccion.getHechos()));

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
    } //TODO: codigo repetido con HechoService, considerar pasar logica a otro lado

    public void updateAll(List<Hecho> hechos){
        coleccionRepository.findAll().forEach(coleccion -> update(coleccion, hechos) );
    }

    @Override
    public void update(Coleccion coleccion, List<Hecho> hechos) {
        List<Hecho> hechosCopia = new ArrayList<>(hechos);

        coleccion.getCriteriosDePertenencia().forEach(pertenencia -> pertenencia.aplicarFiltro(hechosCopia));
        coleccion.getHechos().addAll(hechosCopia);
    }

    @Override
    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        Coleccion coleccion = new Coleccion(coleccionInputDTO.getTituloColeccion(),coleccionInputDTO.getDescripcionColeccion());
        
        update (coleccion, hechoRepository.findAll());

        return coleccionOutputDTO(coleccion);
    }
}
