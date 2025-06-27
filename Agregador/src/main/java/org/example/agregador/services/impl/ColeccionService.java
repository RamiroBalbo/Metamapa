package org.example.agregador.services.impl;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import static org.example.agregador.services.impl.HechoService.getHechoOutputDTO;
import org.example.utils.*;

@Import(ModelMapperConfig.class)

@Service
public class ColeccionService implements IColeccionService {

    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        Coleccion coleccion = new Coleccion(coleccionInputDTO.getTituloColeccion(),coleccionInputDTO.getDescripcionColeccion());

        List<Hecho> hechos = StreamSupport.stream(hechoRepository.findAll().spliterator(),false)
                .toList();

        addHechosToColeccion(coleccion, hechos);

        coleccionRepository.save(coleccion);

        return modelMapper.map(coleccion, ColeccionOutputDTO.class);
    }


    public ColeccionOutputDTO findById(UUID id) {
        return coleccionRepository.findById(id)
                .map(coleccion -> modelMapper.map(coleccion, ColeccionOutputDTO.class))
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + id));
    }

    public List<ColeccionOutputDTO> findAll(){
        Iterable<Coleccion> iterable = coleccionRepository.findAll();
        List<ColeccionOutputDTO> aDevolver = new ArrayList<>();
        iterable.forEach(coleccion -> aDevolver.add(modelMapper.map(coleccion, ColeccionOutputDTO.class)));
        return aDevolver;
    }

    public List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId) {
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        return coleccion.getHechos().stream()
                .map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .collect(Collectors.toList());
    }

    public void updateAll(List<Hecho> hechos){
        coleccionRepository.findAll().forEach(coleccion -> addHechosToColeccion(coleccion, hechos) );
    }

    public void addHechoToColeccionById(UUID hechoId, UUID coleccionId) {
        Hecho hecho = hechoRepository.findById(hechoId)
                .orElseThrow(() -> new RuntimeException("Hecho no encontrado al intentar aniadir hecho a coleccion"));
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new RuntimeException("Coleccion no encontrada al intentar aniadir hecho a coleccion"));

        coleccion.getHechos().add(hecho);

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
                .orElseThrow(() -> new NotFoundException("No se encontro la coleccion en el repositorio"));

        coleccion.getCriteriosDePertenencia().add(filtro);

        coleccionRepository.save(coleccion);
        reload(coleccionID);

    }

    public void deleteFiltroAndReload(UUID coleccionID, Filtro filtro){
        Coleccion coleccion = coleccionRepository.findById(coleccionID)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionID));

        coleccion.getCriteriosDePertenencia().remove(filtro);

        coleccionRepository.save(coleccion);
        reload(coleccionID);
    }

    private void addHechosToColeccion(Coleccion coleccion, List<Hecho> hechos) {
        List <Hecho> hechosNuevos = new ArrayList<>(hechos);

        coleccion.getCriteriosDePertenencia().forEach(filtro -> filtro.aplicarFiltro(hechosNuevos));

        hechosNuevos.forEach(hecho -> coleccion.getHechos().add(hecho));

        coleccionRepository.save(coleccion);
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        return getHechoOutputDTO(hecho);
    }

    private List<HechoOutputDTO> listHechoOutputDTO(List<Hecho> hechos){
        return hechos.stream().map(this::hechoOutputDTO).toList();
    }

    public void patchTituloYDescripcion(UUID coleccionId, String titulo, String descripcion){
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        coleccion.setTitulo(titulo);
        coleccion.setDescripcion(descripcion);

        coleccionRepository.save(coleccion);
    }

    public void deleteColeccionById(UUID coleccionId) {
        coleccionRepository.deleteById(coleccionId);
    }

    @Override
    public List<HechoOutputDTO> obtenerHechosConsensuados(UUID coleccionId){
        Coleccion unaColeccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        if(unaColeccion.getAlgoritmoAsociado() == null){
            return unaColeccion.getHechos().stream().map(this::hechoOutputDTO).toList(); //Si no tiene un algoritmo asociado, todos los hechos estan consensuados
        }

        return unaColeccion.getHechos().stream().
                filter(h -> h.getAlgoritmosDeConsenso().contains(unaColeccion.getAlgoritmoAsociado())).map(this::hechoOutputDTO).
                toList();
    }

    @Override
    public void modificarAlgoritmoDeConsenso(UUID coleccionId, AlgoritmoDeConsenso unAlgoritmo){
        Coleccion unaColeccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        unaColeccion.setAlgoritmoAsociado(unAlgoritmo);
    }
}
