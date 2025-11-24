package org.example.agregador.services.impl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.example.agregador.models.dtos.CambioDeHechoDTO;
import org.example.agregador.config.converters.BytesToUUIDConverter;
import org.example.agregador.models.dtos.PageResponseDTO;
import org.example.agregador.models.dtos.inputDTOs.HechoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoMapaDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.config.converters.HechoMapaProjection;
import org.example.agregador.models.entities.ubicacion.Ciudad;
import org.example.agregador.models.entities.ubicacion.Municipio;
import org.example.agregador.models.entities.ubicacion.Provincia;
import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.IUbicacionRepository;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IUbicacionService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.UnauthorizedException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;


@Import(ModelMapperConfig.class)

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IUbicacionRepository ubicacionRepository;

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private IColeccionesRepository coleccionRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public HechoOutputDTO findById(UUID id) {
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No se encontró el hecho con ID: " + id));

        HechoOutputDTO dto = modelMapper.map(hecho, HechoOutputDTO.class);

        Ubicacion ubicacion = hecho.getUbicacion();
        if (ubicacion != null) {
            
            if (ubicacion.getLatitud() != null) dto.setLat(ubicacion.getLatitud());
            if (ubicacion.getLongitud() != null) dto.setLon(ubicacion.getLongitud());
            if (ubicacion.getCalle() != null) dto.setCalle(ubicacion.getCalle());
            if (ubicacion.getAltura() != null) dto.setAltura(ubicacion.getAltura());


            Ciudad ciudad = ubicacion.getCiudad();
            if (ciudad != null && ciudad.getNombre() != null) {
                dto.setCiudad(ciudad.getNombre());
            }


            Municipio municipio = ubicacion.getMunicipio();
            if (municipio != null && municipio.getNombre() != null) {
                dto.setMunicipio(municipio.getNombre());
            }


            Provincia provincia = ubicacion.getProvincia();
            if (provincia != null && provincia.getNombre() != null) {
                dto.setProvincia(provincia.getNombre());
            }
        }

        return dto;
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        return hechos.stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();
    }

    @Override
    public Page<HechoOutputDTO> getMisHechos(UUID contribuyenteId,int page,int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<Hecho> hechos = hechoRepository.findHechosByContribuyenteId(contribuyenteId,pageable);
        return hechos.map(HechoOutputDTO::fromEntity);
    }

    @Override
    public Page<HechoOutputDTO> obtenerHechosPaginados(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        Page<Hecho> pageEntities= hechoRepository.findAll(pageable);
        return pageEntities.map(HechoOutputDTO::fromEntity);
    }

    @Override
    public HechoOutputDTO update(UUID id, UUID personaId, HechoInputDTO dto) {
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No se encontró el hecho con ID: " + id));

        // Verificar si el contribuyente es el propietario del hecho
        if (!hecho.getContribuyente().getId().equals(personaId)) {
            throw new UnauthorizedException("No tienes permiso para modificar este hecho");
        }

        // Verificar si el hecho puede ser modificado (dentro de los 7 días)
        if (!hecho.esValidoModificarlo()) {
            throw new ConflictException("El hecho no puede ser modificado después de 7 días de su creación");
        }

        // Actualizar los campos del hecho
        if (dto.getTitulo() != null) {
            hecho.setTitulo(dto.getTitulo());
        }
        if (dto.getDescripcion() != null) {
            hecho.setDescripcion(dto.getDescripcion());
        }
        if (dto.getCategoria() != null) {
            hecho.setCategoria(new Categoria(dto.getCategoria()));
        }
        if (dto.getFechaDelAcontecimiento() != null) {
            hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        }
        if (dto.getMultimediaPaths() != null && !dto.getMultimediaPaths().isEmpty()) {
            hecho.setMultimediaPaths(dto.getMultimediaPaths());
        }

        if (dto.getInputUbicacion() != null) {

            Ubicacion ubicacion = ubicacionService.update(hecho.getUbicacion().getId(), dto.getInputUbicacion());

            hecho.setUbicacion(ubicacion);
        }


        Hecho hechoActualizado = hechoRepository.save(hecho);


        return modelMapper.map(hechoActualizado, HechoOutputDTO.class);
    }

    public List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId) {
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        List<HechoOutputDTO> hechos = coleccion.getHechos().stream()
                .map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .toList();

        if(hechos.isEmpty()){
            throw new NotFoundException("La coleccion no tiene hechos cargados");
        }

        return hechos;
    }

    @Override
    public List<HechoOutputDTO> buscarPorTexto(String texto) {
        return hechoRepository.buscarPorTexto(texto).stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();
    }

    @Override
    public void eliminarHecho(UUID id){
        Hecho hecho = hechoRepository.findById(id).
            orElseThrow(() -> new EntityNotFoundException("Hecho no encontrado con id: " + id));

        List<Coleccion> colecciones = coleccionRepository.findAll();
        colecciones.forEach(coleccion -> {
            coleccion.getHechos().removeIf(h -> h.getId().equals(hecho.getId()));
            coleccionRepository.save(coleccion);
        });
        hechoRepository.delete(hecho);
    }

    public void marcarHechoComoDenunciado(UUID id){
        Hecho hecho = hechoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Hecho no encontrado con id: " + id));

        hecho.setHechoDenunciado(true);

        hechoRepository.save(hecho);
    }

    @Override
    public void realizarCambioSobreHecho(CambioDeHechoDTO dto){
        Hecho hecho = hechoRepository.findById(dto.getHechoId()).
                orElseThrow(() -> new NotFoundException("No se encontró el hecho"));
        Estado estado= dto.getEstado();
        hecho.setEstado(estado);
    }

    @Autowired
    private BytesToUUIDConverter bytesToUUIDConverter;

    @Transactional
    @Cacheable("hechosParaMapa")
    public PageResponseDTO<HechoMapaDTO> getHechosMapaPaginados(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<HechoMapaProjection> pageResults = hechoRepository.getHechosMapa(pageable);

        Page<HechoMapaDTO> hechosMapeados = pageResults.map(p -> new HechoMapaDTO(
                p.getTitulo(),
                bytesToUUIDConverter.convert(p.getId()),
                p.getLatitud(),
                p.getLongitud()));

        return PageResponseDTO.fromPage(hechosMapeados);
    }


    //ESTO BORRA EL CACHE (EXPLICO POR LAS DUDAS)
    @Scheduled(fixedRate = 30 * 60 * 1000)
    @CacheEvict(value = "hechosParaMapa", allEntries = true)
    public void limpiarCacheHechosMapa() {
        System.out.println("Borrado programado del cache 'hechosParaMapa'...");
    }
}
