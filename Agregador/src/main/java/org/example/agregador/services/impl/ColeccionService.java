package org.example.agregador.services.impl;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.inputDTOs.ColeccionInputDTO;
import org.example.agregador.models.dtos.inputDTOs.FiltroRequestDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioFechaDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioStringDTO;
import org.example.agregador.models.dtos.inputDTOs.criteriosDTOs.CriterioUbicacionDTO;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.dtos.outputDTOs.ColeccionOutputDTO;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.filtro.FactoryFiltro;
import org.example.agregador.models.entities.filtro.Filtro;
import org.example.agregador.models.entities.filtro.TipoFiltro;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IFiltroRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.strategies.AlgoritmoAbsoluto;
import org.example.agregador.strategies.AlgoritmoMayoriaSimple;
import org.example.agregador.strategies.AlgoritmoMultiplesMenciones;
import org.example.agregador.strategies.IAlgoritmoConsenso;
import org.example.agregador.utils.AlgoritmoInputFactory;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Import(ModelMapperConfig.class)
@Service
public class ColeccionService implements IColeccionService {

    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);

    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IFiltroRepository filtroRepository;
    @Autowired
    private FactoryFiltro factoryFiltro;

    public ColeccionOutputDTO create(ColeccionInputDTO coleccionInputDTO) {
        logger.info("Iniciando creación de colección: '{}'", coleccionInputDTO.getTituloColeccion());
        long startTime = System.currentTimeMillis();

        try {
            Coleccion coleccion = new Coleccion(
                    coleccionInputDTO.getTituloColeccion(),
                    coleccionInputDTO.getDescripcionColeccion()
            );

            String algoritmoDeConsenso = coleccionInputDTO.getAlgoritmoDeConsenso();
            if (algoritmoDeConsenso == null || algoritmoDeConsenso.trim().isEmpty()) {
                throw new ValidationException("El algoritmo de consenso es obligatorio y no puede estar vacío");
            }

            algoritmoDeConsenso = algoritmoDeConsenso.toLowerCase().trim();

            switch (algoritmoDeConsenso) {
                case "absoluta":
                    coleccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
                    break;
                case "multiplesmenciones":
                    coleccion.setUnAlgoritmo(new AlgoritmoMultiplesMenciones());
                    break;
                case "mayoriasimple":
                    coleccion.setUnAlgoritmo(new AlgoritmoMayoriaSimple());
                    break;
                case "sinalgoritmo":
                    coleccion.setUnAlgoritmo(null);
                    break;
                default:
                    throw new ValidationException(
                            "Algoritmo de consenso no válido. Los valores permitidos son: 'absoluta', 'multiplesmenciones', 'mayoriasimple', 'sinalgoritmo'"
                    );
            }

            coleccion = coleccionRepository.save(coleccion);
            logger.debug("Colección base guardada con ID: {}", coleccion.getId());

            if (coleccionInputDTO.getFiltros() != null) {
                reemplazarFiltros(coleccion, coleccionInputDTO.getFiltros());
            }

            reload(coleccion.getId());

            Coleccion coleccionActualizada = coleccionRepository.findById(coleccion.getId())
                    .orElse(coleccion);

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Colección creada exitosamente. ID: {}. Tiempo total: {} ms", coleccionActualizada.getId(), endTime);

            return modelMapper.map(coleccionActualizada, ColeccionOutputDTO.class);

        } catch (ValidationException e) {
            logger.warn("Error de validación al crear colección: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al crear colección: {}", e.getMessage(), e);
            throw e;
        }
    }

    public void update(UUID coleccionId, ColeccionInputDTO dto){
        logger.info("Actualizando colección ID: {}", coleccionId);
        long startTime = System.currentTimeMillis();

        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> {
                    logger.error("No se encontró la colección para actualizar. ID: {}", coleccionId);
                    return new NotFoundException("No se encontró la colección con ID: " + coleccionId);
                });

        coleccion.setTitulo(dto.getTituloColeccion());
        coleccion.setDescripcion(dto.getDescripcionColeccion());

        String algoritmo = dto.getAlgoritmoDeConsenso();
        if (algoritmo == null || algoritmo.trim().isEmpty()) {
            throw new ValidationException("El algoritmo de consenso es obligatorio y no puede estar vacío");
        }

        switch (algoritmo.toLowerCase().trim()) {
            case "absoluta":
                coleccion.setUnAlgoritmo(new AlgoritmoAbsoluto());
                break;
            case "multiplesmenciones":
                coleccion.setUnAlgoritmo(new AlgoritmoMultiplesMenciones());
                break;
            case "mayoriasimple":
                coleccion.setUnAlgoritmo(new AlgoritmoMayoriaSimple());
                break;
            case "sinalgoritmo":
                coleccion.setUnAlgoritmo(null);
                break;
            default:
                throw new ValidationException(
                        "Algoritmo de consenso no válido. Los valores permitidos son: 'absoluta', 'multiplesmenciones', 'mayoriasimple', 'sinalgoritmo'"
                );
        }

        coleccionRepository.save(coleccion);

        if (dto.getFiltros() != null) {
            reemplazarFiltros(coleccion, dto.getFiltros());
        }

        reload(coleccionId);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Colección ID: {} actualizada correctamente. Tiempo: {} ms", coleccionId, endTime);
    }

    public ColeccionOutputDTO findById(UUID id) {
        logger.debug("Buscando colección por ID: {}", id);
        return coleccionRepository.findById(id)
                .map(coleccion -> {
                    ColeccionOutputDTO dto = modelMapper.map(coleccion, ColeccionOutputDTO.class);
                    dto.setHechos(Collections.emptyList());
                    return dto;
                })
                .orElseThrow(() -> {
                    logger.warn("Colección no encontrada ID: {}", id);
                    return new NotFoundException("No se encontró la colección con ID: " + id);
                });
    }

    public Page<ColeccionOutputDTO> findAll(int page, int size, String titulo){
        logger.info("Listando colecciones. Page: {}, Size: {}, TituloFilter: '{}'", page, size, titulo);
        Pageable pageable = PageRequest.of(page, size);

        Specification<Coleccion> spec = (root, query, criteriaBuilder) -> {
            if (titulo != null && !titulo.isBlank()) {
                Predicate predicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("titulo")),
                        "%" + titulo.toLowerCase() + "%"
                );
                return predicate;
            }
            return criteriaBuilder.conjunction();
        };

        Page<Coleccion> colecciones = coleccionRepository.findAll(spec, pageable);

        return colecciones.map(coleccion -> {
            ColeccionOutputDTO dto = new ColeccionOutputDTO();
            dto.setIdColeccion(coleccion.getId());
            dto.setTituloColeccion(coleccion.getTitulo());
            dto.setDescripcionColeccion(coleccion.getDescripcion());

            if (coleccion.getUnAlgoritmo() != null) {
                dto.setAlgoritmoDeConsenso(coleccion.getUnAlgoritmo().getTipoAlgoritmo());
            }
            dto.setHechos(new ArrayList<>());
            return dto;
        });
    }

    @Transactional
    public void actualizarHechosDeColecciones(List<Hecho> hechos){
        logger.info("Iniciando actualización masiva de hechos en todas las colecciones.");
        long startTime = System.currentTimeMillis();

        coleccionRepository.findAll().forEach(coleccion -> addHechosToColeccion(coleccion, hechos));

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Actualización masiva completada. Tiempo: {} ms", endTime);
    }

    public void addHechoToColeccionById(UUID hechoId, UUID coleccionId) {
        logger.info("Agregando hecho ID: {} a colección ID: {}", hechoId, coleccionId);

        Hecho hecho = hechoRepository.findById(hechoId)
                .orElseThrow(() -> new NotFoundException("No se encontró el hecho con ID: " + hechoId));
        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        coleccion.getHechos().add(hecho);

        coleccionRepository.save(coleccion);
    }

    public void reload(UUID coleccionId){
        logger.info("Recargando hechos de la colección ID: {}", coleccionId);
        long startTime = System.currentTimeMillis();

        Coleccion coleccion = coleccionRepository.findById(coleccionId)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
        coleccion.getHechos().clear();

        List<Hecho> hechos = StreamSupport.stream(hechoRepository.findAll().spliterator(),false)
                .toList();

        addHechosToColeccion(coleccion, hechos);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Reload finalizado para Colección ID: {}. Tiempo: {} ms", coleccionId, endTime);
    }

    public void addFiltroAndReload(UUID coleccionID, Filtro filtro){
        logger.info("Agregando filtro a colección ID: {}", coleccionID);
        Coleccion coleccion = coleccionRepository.findById(coleccionID)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionID));

        Filtro filtroGuardado = filtroRepository.save(filtro);

        coleccion.getCriteriosDePertenencia().add(filtroGuardado);

        coleccionRepository.save(coleccion);
        reload(coleccionID);
    }

    public void deleteFiltroAndReload(UUID coleccionID, Filtro filtro){
        logger.info("Eliminando filtro de colección ID: {}", coleccionID);
        Coleccion coleccion = coleccionRepository.findById(coleccionID)
                .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionID));

        coleccion.getCriteriosDePertenencia().remove(filtro);

        coleccionRepository.save(coleccion);
        reload(coleccionID);
    }

    private void addHechosToColeccion(Coleccion coleccion, List<Hecho> hechos) {
        List<Hecho> hechosFiltrados = new ArrayList<>(hechos);

        for (Filtro filtro : coleccion.getCriteriosDePertenencia()) {
            hechosFiltrados = filtro.aplicarFiltro(hechosFiltrados);
        }

        coleccion.getHechos().clear();

        for (Hecho hecho : hechosFiltrados) {
            Hecho managedHecho = hechoRepository.findById(hecho.getId()).orElse(hecho);
            coleccion.getHechos().add(managedHecho);
        }

        coleccionRepository.save(coleccion);
    }

    public void deleteColeccionById(UUID coleccionId) {
        logger.info("Eliminando colección ID: {}", coleccionId);
        coleccionRepository.deleteById(coleccionId);
    }


    @Override
    public ColeccionOutputDTO configurarAlgoritmoConsenso(UUID coleccionId, AlgoritmoDeConsenso algoritmo){
        logger.info("Configurando algoritmo {} para colección ID: {}", algoritmo, coleccionId);

        Coleccion coleccion = coleccionRepository.findById(coleccionId).
                orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

        IAlgoritmoConsenso algoritmoCons = AlgoritmoInputFactory.obtenerAlgoritmo(algoritmo);
        coleccion.setUnAlgoritmo(algoritmoCons);
        coleccionRepository.save(coleccion);

        return modelMapper.map(coleccion,ColeccionOutputDTO.class);
    }

    public Page<HechoOutputDTO> navegacionUnificada(UUID coleccionId, String tipoConsenso, List<Filtro> filtros, int page, int size) {
        logger.debug("Navegación unificada. Colección: {}, Tipo: {}, Page: {}", coleccionId, tipoConsenso, page);

        Pageable pageable = PageRequest.of(page, size);
        List<Hecho> listaBaseDeHechos;
        switch (tipoConsenso) {
            case "Curada":
                Coleccion coleccionCurada = coleccionRepository.findById(coleccionId)
                        .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));

                if(coleccionCurada.getUnAlgoritmo() != null) {
                    coleccionCurada.actuarSegunAlgoritmo();
                    AlgoritmoDeConsenso algoritmoAusar = coleccionCurada.getUnAlgoritmo().getTipoAlgoritmo();
                    listaBaseDeHechos = coleccionCurada.getHechos().stream()
                            .filter(hecho -> hecho.getAlgoritmosDeConsenso().contains(algoritmoAusar))
                            .collect(Collectors.toList());
                } else {
                    listaBaseDeHechos = new ArrayList<>(coleccionCurada.getHechos());
                }
                break;

            case "Irrestricta":
            default:
                Coleccion coleccionIrrestricta = coleccionRepository.findById(coleccionId)
                        .orElseThrow(() -> new NotFoundException("No se encontró la colección con ID: " + coleccionId));
                listaBaseDeHechos = new ArrayList<>(coleccionIrrestricta.getHechos());
                break;
        }

        List<Hecho> hechosFiltrados = aplicarFiltrosAdicionales(listaBaseDeHechos, filtros);

        int totalElements = hechosFiltrados.size();
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<Hecho> hechosPaginados = hechosFiltrados.subList(fromIndex, toIndex);
        List<HechoOutputDTO> contenido = hechosPaginados.stream()
                .map(HechoOutputDTO::fromEntity)
                .collect(Collectors.toList());

        return new PageImpl<>(contenido, pageable, totalElements);
    }

    private List<Hecho> aplicarFiltrosAdicionales(List<Hecho> hechos, List<Filtro> filtros) {
        if (filtros == null || filtros.isEmpty()) {
            return hechos;
        }

        List<Hecho> hechosFiltrados = new ArrayList<>(hechos);
        for (Filtro filtro : filtros) {
            hechosFiltrados = filtro.aplicarFiltro(hechosFiltrados);
        }
        return hechosFiltrados;
    }

    public List<ColeccionOutputDTO> getDestacadas() {
        logger.info("Obteniendo colecciones destacadas");
        List<Coleccion> colecciones = coleccionRepository.findTop2ByOrderByIdAsc();

        return colecciones.stream().map(coleccion -> {
            ColeccionOutputDTO dto = modelMapper.map(coleccion, ColeccionOutputDTO.class);
            return dto;
        }).toList();
    }

    @Transactional
    public boolean coleccionExistsByTitulo(String titulo) {
        return coleccionRepository.existsByTitulo(titulo);
    }

    private void reemplazarFiltros(Coleccion coleccion, List<FiltroRequestDTO> filtrosDTO) {
        logger.debug("Reemplazando filtros para colección ID: {}", coleccion.getId());

        coleccion.getCriteriosDePertenencia().clear();

        if (filtrosDTO == null || filtrosDTO.isEmpty()) {
            coleccionRepository.save(coleccion);
            return;
        }

        List<Filtro> nuevosFiltros = construirFiltrosDesdeRequest(filtrosDTO);

        for (Filtro filtro : nuevosFiltros) {
            Filtro guardado = filtroRepository.save(filtro);
            coleccion.getCriteriosDePertenencia().add(guardado);
        }

        coleccionRepository.save(coleccion);
    }

    private List<Filtro> construirFiltrosDesdeRequest(List<FiltroRequestDTO> filtrosDTO) {
        List<Filtro> resultado = new ArrayList<>();
        Set<TipoFiltro> tiposUsados = new HashSet<>();

        for (FiltroRequestDTO req : filtrosDTO) {
            if (req == null || req.getTipoFiltro() == null) {
                continue;
            }

            TipoFiltro tipo = req.getTipoFiltro();

            if (tiposUsados.contains(tipo)) {
                logger.warn("Intento de agregar filtro duplicado de tipo: {}", tipo);
                throw new ValidationException("No se puede agregar más de un criterio del tipo " + tipo);
            }

            Filtro filtro = construirFiltroDesdeRequest(req);
            if (filtro != null) {
                resultado.add(filtro);
                tiposUsados.add(tipo);
            }
        }

        return resultado;
    }

    private Filtro construirFiltroDesdeRequest(FiltroRequestDTO req) {
        TipoFiltro tipo = req.getTipoFiltro();

        switch (tipo) {
            case FILTRO_POR_TITULO:
            case FILTRO_POR_ETIQUETA:
            case FILTRO_POR_CATEGORIA:
            case FILTRO_POR_ORIGEN:
            case FILTRO_POR_CONTRIBUYENTE: {
                if (req.getValor() == null || req.getValor().isBlank()) {
                    throw new ValidationException("El filtro " + tipo + " requiere un 'valor' no vacío");
                }
                CriterioStringDTO criterio = new CriterioStringDTO(req.getValor());
                return factoryFiltro.crearFiltro(tipo, criterio);
            }
            case FILTRO_POR_UBICACION: {
                CriterioUbicacionDTO criterio = new CriterioUbicacionDTO();
                criterio.setProvincia(req.getProvincia());
                criterio.setMunicipio(req.getMunicipio());
                criterio.setCiudad(req.getCiudad());
                return factoryFiltro.crearFiltro(TipoFiltro.FILTRO_POR_UBICACION, criterio);
            }
            case FILTRO_POR_FECHAS_DE_ACONTECIMIENTO:
            case FILTRO_POR_FECHAS_DE_CARGA: {
                CriterioFechaDTO criterio = new CriterioFechaDTO(
                        req.getFechaDesde(),
                        req.getFechaHasta()
                );
                return factoryFiltro.crearFiltro(tipo, criterio);
            }
            default:
                logger.error("Tipo de filtro desconocido o no soportado: {}", tipo);
                throw new ValidationException("Tipo de filtro no soportado aún en create/update: " + tipo);
        }
    }
}