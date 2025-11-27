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
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.IUbicacionRepository;
import org.example.agregador.services.ICategoriaService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IUbicacionService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.UnauthorizedException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(HechoService.class);

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IUbicacionRepository ubicacionRepository;

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Autowired
    private IColeccionesRepository coleccionRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public HechoOutputDTO findById(UUID id) {
        logger.debug("Buscando hecho por ID: {}", id);
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Hecho no encontrado ID: {}", id);
                    return new NotFoundException("No se encontró el hecho con ID: " + id);
                });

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
        logger.info("Solicitando listado completo de hechos.");
        long startTime = System.currentTimeMillis();

        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        List<HechoOutputDTO> result = hechos.stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Recuperados {} hechos. Tiempo: {} ms", result.size(), endTime);
        return result;
    }

    @Override
    public Page<HechoOutputDTO> getMisHechos(UUID contribuyenteId, int page, int size){
        logger.info("Obteniendo historial de hechos para Contribuyente ID: {}, Page: {}, Size: {}", contribuyenteId, page, size);
        Pageable pageable = PageRequest.of(page,size);
        Page<Hecho> hechos = hechoRepository.findHechosByContribuyenteId(contribuyenteId,pageable);
        return hechos.map(HechoOutputDTO::fromEntity);
    }

    @Override
    public Page<HechoOutputDTO> obtenerHechosPaginados(int page, int size){
        logger.info("Obteniendo hechos paginados. Page: {}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Hecho> pageEntities= hechoRepository.findAll(pageable);
        return pageEntities.map(HechoOutputDTO::fromEntity);
    }

    @Override
    public HechoOutputDTO update(UUID id, UUID personaId, HechoInputDTO dto) {
        logger.info("Solicitud de actualización de Hecho ID: {} por Usuario ID: {}", id, personaId);
        long startTime = System.currentTimeMillis();

        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Error al actualizar: Hecho ID {} no encontrado", id);
                    return new NotFoundException("No se encontró el hecho con ID: " + id);
                });

        if (!hecho.getContribuyente().getId().equals(personaId)) {
            logger.warn("Intento de modificación no autorizada. Usuario: {}, Dueño: {}", personaId, hecho.getContribuyente().getId());
            throw new UnauthorizedException("No tienes permiso para modificar este hecho");
        }

        if (!hecho.esValidoModificarlo()) {
            logger.warn("Intento de modificación fuera de plazo para Hecho ID: {}", id);
            throw new ConflictException("El hecho no puede ser modificado después de 7 días de su creación");
        }

        if (dto.getTitulo() != null) {
            hecho.setTitulo(dto.getTitulo());
        }
        if (dto.getDescripcion() != null) {
            hecho.setDescripcion(dto.getDescripcion());
        }
        if (dto.getCategoria().getNombre() != null) {
            Categoria cat = categoriaRepository.findByNombre(dto.getCategoria().getNombre());
            hecho.setCategoria(cat);
        }
        if (dto.getFechaDelAcontecimiento() != null) {
            hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        }
        if (dto.getMultimediaPaths() != null && !dto.getMultimediaPaths().isEmpty()) {
            hecho.setMultimediaPaths(dto.getMultimediaPaths());
        }

        if (dto.getInputUbicacion() != null) {
            logger.debug("Actualizando ubicación asociada al hecho...");
            Ubicacion ubicacion = ubicacionService.update(hecho.getUbicacion().getId(), dto.getInputUbicacion());
            hecho.setUbicacion(ubicacion);
        }

        Hecho hechoActualizado = hechoRepository.save(hecho);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Hecho ID: {} actualizado correctamente. Tiempo: {} ms", id, endTime);

        return modelMapper.map(hechoActualizado, HechoOutputDTO.class);
    }

    public List<HechoOutputDTO> getAllHechosFromColeccion(UUID coleccionId) {
        logger.info("Recuperando hechos de la colección ID: {}", coleccionId);
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> {
                    logger.error("Colección ID {} no encontrada.", coleccionId);
                    return new NotFoundException("No se encontró la colección con ID: " + coleccionId);
                });

        List<HechoOutputDTO> hechos = coleccion.getHechos().stream()
                .map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .toList();

        if(hechos.isEmpty()){
            logger.warn("La colección ID {} no contiene hechos.", coleccionId);
            throw new NotFoundException("La coleccion no tiene hechos cargados");
        }

        logger.info("Se encontraron {} hechos en la colección.", hechos.size());
        return hechos;
    }

    @Override
    public List<HechoOutputDTO> buscarPorTexto(String texto) {
        logger.info("Buscando hechos por texto: '{}'", texto);
        long startTime = System.currentTimeMillis();

        List<HechoOutputDTO> result = hechoRepository.buscarPorTexto(texto).stream()
                .map(h -> modelMapper.map(h, HechoOutputDTO.class))
                .toList();

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Búsqueda finalizada. Resultados: {}. Tiempo: {} ms", result.size(), endTime);
        return result;
    }

    @Override
    public void eliminarHecho(UUID id){
        logger.info("Iniciando eliminación de Hecho ID: {}", id);
        long startTime = System.currentTimeMillis();

        Hecho hecho = hechoRepository.findById(id).
                orElseThrow(() -> {
                    logger.error("Error al eliminar: Hecho ID {} no encontrado.", id);
                    return new EntityNotFoundException("Hecho no encontrado con id: " + id);
                });

        List<Coleccion> colecciones = coleccionRepository.findAll();
        logger.debug("Limpiando referencias del hecho en {} colecciones...", colecciones.size());

        colecciones.forEach(coleccion -> {
            coleccion.getHechos().removeIf(h -> h.getId().equals(hecho.getId()));
            coleccionRepository.save(coleccion);
        });

        hechoRepository.delete(hecho);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Hecho ID: {} eliminado correctamente. Tiempo: {} ms", id, endTime);
    }

    public void marcarHechoComoDenunciado(UUID id){
        logger.info("Marcando hecho ID: {} como denunciado.", id);
        Hecho hecho = hechoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Hecho no encontrado con id: " + id));

        hecho.setHechoDenunciado(true);

        hechoRepository.save(hecho);
    }

    @Override
    public void realizarCambioSobreHecho(CambioDeHechoDTO dto){
        logger.info("Realizando cambio de estado sobre Hecho ID: {}. Nuevo Estado: {}", dto.getHechoId(), dto.getEstado());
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
        logger.info("Solicitando hechos para mapa (Cacheable). Page: {}, Size: {}", page, size);
        long startTime = System.currentTimeMillis();

        Pageable pageable = PageRequest.of(page, size);

        Page<HechoMapaProjection> pageResults = hechoRepository.getHechosMapa(pageable);

        Page<HechoMapaDTO> hechosMapeados = pageResults.map(p -> new HechoMapaDTO(
                p.getTitulo(),
                bytesToUUIDConverter.convert(p.getId()),
                p.getLatitud(),
                p.getLongitud()));

        long endTime = System.currentTimeMillis() - startTime;
        logger.debug("Consulta de hechos para mapa finalizada. Tiempo: {} ms", endTime);

        return PageResponseDTO.fromPage(hechosMapeados);
    }


    @Scheduled(fixedRate = 30 * 60 * 1000)
    @CacheEvict(value = "hechosParaMapa", allEntries = true)
    public void limpiarCacheHechosMapa() {
        logger.info("Ejecutando limpieza programada del cache 'hechosParaMapa'...");
    }
}