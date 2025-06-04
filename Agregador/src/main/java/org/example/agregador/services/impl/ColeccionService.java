package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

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
                .orElseThrow(() -> new RuntimeException("Colección no encontrada al buscarla por ID"));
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
        coleccionRepository.findAll().forEach(coleccion -> addHechosToColeccion(coleccion, hechos) );
    }

    @Override
    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        Coleccion coleccion = new Coleccion(coleccionInputDTO.getTituloColeccion(),coleccionInputDTO.getDescripcionColeccion());

        List<Hecho> hechos = StreamSupport.stream(hechoRepository.findAll().spliterator(),false)
                        .toList();

        addHechosToColeccion(coleccion, hechos);

        coleccionRepository.save(coleccion);

        return coleccionOutputDTO(coleccion);
    }

    public void addHechoToColeccionById(UUID hechoId, UUID coleccionId) {
        Hecho hecho = hechoRepository.findById(hechoId)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado al intentar aniadir hecho a coleccion"));
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new RuntimeException("Coleccion no encontrada al intentar aniadir hecho a coleccion"));

        coleccion.getHechos().add(hecho);

        coleccionRepository.save(coleccion);
    }

    private void addHechosToColeccion(Coleccion coleccion, List<Hecho> hechos) {
        List <Hecho> hechosNuevos = new ArrayList<>(hechos);

        coleccion.getCriteriosDePertenencia().forEach(filtro -> filtro.aplicarFiltro(hechosNuevos));

        hechosNuevos.forEach(hecho -> coleccion.getHechos().add(hecho));

        coleccionRepository.save(coleccion);
    }

    public void reload(UUID coleccionId){

        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new RuntimeException("Coleccion no encontrada en reload"));
        coleccion.getHechos().clear();

        List<Hecho> hechos = StreamSupport.stream(hechoRepository.findAll().spliterator(),false)
                .toList();

        addHechosToColeccion(coleccion, hechos);

    }

    public void addFiltroAndReload(UUID coleccionID, Filtro filtro){
        Coleccion coleccion = coleccionRepository.findById(coleccionID)
                .orElseThrow(() -> new RuntimeException("Coleccion no encontrada en addFiltroAndReload"));

        coleccion.getCriteriosDePertenencia().add(filtro);

        coleccionRepository.save(coleccion);
        reload(coleccionID);

    }
}
