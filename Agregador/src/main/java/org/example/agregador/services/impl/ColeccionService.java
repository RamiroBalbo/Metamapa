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
import org.example.agregador.strategies.AlgoritmoAbsoluto;
import org.example.agregador.strategies.AlgoritmoMayoriaSimple;
import org.example.agregador.strategies.AlgoritmoMultiplesMenciones;
import org.example.agregador.strategies.IAlgoritmoConsenso;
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

@Import(ModelMapperConfig.class)

@Service
public class ColeccionService implements IColeccionService {

    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;


    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        Coleccion coleccion = new Coleccion(
                coleccionInputDTO.getTituloColeccion(),
                coleccionInputDTO.getDescripcionColeccion()
        );

        //TODO: Estaria bueno pasarlo a un enum
        switch (coleccionInputDTO.getAlgoritmoDeConsenso()) {
            case "absoluta":
                coleccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
                break;
            case "multiplesmenciones":
                coleccion.setUnAlgoritmo(new AlgoritmoMultiplesMenciones());
                break;
            case "mayoriasimple":
                coleccion.setUnAlgoritmo(new AlgoritmoMayoriaSimple());
                break;
            default:
                coleccion.setUnAlgoritmo(null);
                break;
        }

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

    public void actualizarHechosDeColecciones(List<Hecho> hechos){
        coleccionRepository.findAll().forEach(coleccion -> addHechosToColeccion(coleccion, hechos) );
    }

    public void addHechoToColeccionById(UUID hechoId, UUID coleccionId) {
        Hecho hecho = hechoRepository.findById(hechoId)
                .orElseThrow(() -> new NotFoundException("No se encontró el hecho con ID: " + hechoId));
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        coleccion.getHechos().add(hecho);

        coleccionRepository.save(coleccion);
    }

    public void reload(UUID coleccionId){

        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        coleccion.getHechos().clear();

        List<Hecho> hechos = StreamSupport.stream(hechoRepository.findAll().spliterator(),false)
                .toList();

        addHechosToColeccion(coleccion, hechos);

    }

    public void addFiltroAndReload(UUID coleccionID, Filtro filtro){
        Coleccion coleccion = coleccionRepository.findById(coleccionID)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionID));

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
        List<Hecho> hechosNuevos = new ArrayList<>(hechos);

        coleccion.getCriteriosDePertenencia().forEach(filtro -> filtro.aplicarFiltro(hechosNuevos));

        for (Hecho hecho : hechosNuevos) {
            Hecho managedHecho = hechoRepository.findById(hecho.getId()).orElse(hecho);
            coleccion.getHechos().add(managedHecho);
        }

        coleccionRepository.save(coleccion);
    }


    // TODO: Usar un inputDTO para todos los parametros que se consideren necesarios
    // hay q evaluar por cada parametro que pasen si es null
    public void update(UUID coleccionId, String titulo, String descripcion){
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        coleccion.setTitulo(titulo);
        coleccion.setDescripcion(descripcion);

        coleccionRepository.save(coleccion);
    }

    public void deleteColeccionById(UUID coleccionId) {
        coleccionRepository.deleteById(coleccionId);
    }


    public List<HechoOutputDTO> navegacionIrrestricta(UUID coleccionId){
        Coleccion unaColeccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        List<Hecho> hechos = unaColeccion.getHechos();
        return hechos.stream().map(h->modelMapper.map(h,HechoOutputDTO.class)).toList();
    }


    public List<HechoOutputDTO> navegacionCurada(UUID coleccionId){
        Coleccion unaColeccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        if(unaColeccion.getUnAlgoritmo() == null){
            List<Hecho> hechos = unaColeccion.getHechos();
            return hechos.stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList(); //TODO: ver de delegarlo
            //Si no tiene un algoritmo asociado, todos los hechos estan consensuados
        }

        unaColeccion.actuarSegunAlgoritmo();
        AlgoritmoDeConsenso algoritmoAusar = unaColeccion.getUnAlgoritmo().getTipoAlgoritmo();

        return unaColeccion.getHechos().stream().filter(hecho -> hecho.getAlgoritmosDeConsenso().contains(algoritmoAusar))
                .map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();
    }

    //TODO: Unificar con Update
    public void modificarAlgoritmoDeConsenso(UUID coleccionId, IAlgoritmoConsenso unAlgoritmo){
        Coleccion unaColeccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        unaColeccion.setUnAlgoritmo(unAlgoritmo);
    }

    public List<HechoOutputDTO> navegacionFiltrada(UUID coleccionId, List<Filtro> filtros){
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        List<Hecho> hechosFiltrados = new ArrayList<>(coleccion.getHechos());

        if (filtros != null) {
            for (Filtro filtro : filtros) {
                hechosFiltrados = filtro.aplicarFiltro(hechosFiltrados);
            }
        }

        return hechosFiltrados.stream()
                .map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .collect(Collectors.toList());

    }
}
