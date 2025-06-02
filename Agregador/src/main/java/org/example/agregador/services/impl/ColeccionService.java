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

import static org.example.agregador.services.impl.HechoService.getHechoOutputDTO;

@Service
public class ColeccionService implements IColeccionService {

    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IHechoRepository hechoRepository;

    public ColeccionOutputDTO findById(UUID id) {
        return coleccionRepository.findById(id)
                .map(this::coleccionOutputDTO)
                .orElseThrow(() -> new RuntimeException("Colección no encontrada"));
    }

    public List<ColeccionOutputDTO> findAll(){
        Iterable<Coleccion> iterable = coleccionRepository.findAll();
        List<ColeccionOutputDTO> aDevolver = new ArrayList<>();
        iterable.forEach(coleccion -> aDevolver.add(coleccionOutputDTO(coleccion)));
        return aDevolver;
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
        return getHechoOutputDTO(hecho);
    }

    public void updateAll(List<Hecho> hechos){
        coleccionRepository.findAll().forEach(coleccion -> coleccionRepository.update(coleccion, hechos) );
    }

    @Override
    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        Coleccion coleccion = new Coleccion(coleccionInputDTO.getTituloColeccion(),coleccionInputDTO.getDescripcionColeccion());
        
        coleccionRepository.update(coleccion, hechoRepository.findAll());

        coleccionRepository.save(coleccion);

        return coleccionOutputDTO(coleccion);
    }

    public void addHechoToColeccion(UUID hechoId, UUID coleccionId) {
        Hecho hecho = hechoRepository.findById(hechoId)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new RuntimeException("Coleccion no encontrada"));

        coleccion.getHechos().add(hecho);

        coleccionRepository.save(coleccion);
    }
}
