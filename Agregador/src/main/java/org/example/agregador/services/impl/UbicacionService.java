package org.example.agregador.services.impl;

import jakarta.annotation.PostConstruct;
import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.dtos.outputDTOs.UbicacionFijaOutputDTO;
import org.example.agregador.models.entities.ubicacion.Ciudad;
import org.example.agregador.models.entities.ubicacion.Municipio;
import org.example.agregador.models.entities.ubicacion.Provincia;
import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.example.agregador.models.repositories.ICiudadRepository;
import org.example.agregador.models.repositories.IMunicipioRepository;
import org.example.agregador.models.repositories.IProvinciaRepository;
import org.example.agregador.models.repositories.IUbicacionRepository;
import org.example.agregador.services.IUbicacionService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDAO.CsvDaoMapper;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Import({ModelMapperConfig.class, CsvDaoMapper.class})
@Service
public class UbicacionService implements IUbicacionService {

    private static final Logger logger = LoggerFactory.getLogger(UbicacionService.class);

    @Autowired
    private ModelMapper modelDTO;

    @Autowired
    private IUbicacionRepository ubicacionRepository;

    @Autowired
    private ICiudadRepository ciudadRepository;

    @Autowired
    private IProvinciaRepository provinciaRepository;

    @Autowired
    private IMunicipioRepository municipioRepository;

    @Autowired
    private ResourceLoader resourceLoader;

    @PostConstruct
    public void inicializarUbicaciones() throws IOException {
        logger.info("Iniciando carga masiva de ubicaciones fijas desde CSV (localidad_bahra.csv)...");
        long startTime = System.currentTimeMillis();

        try {
            Resource resource = resourceLoader.getResource("classpath:localidad_bahra.csv");
            File file = resource.getFile();
            List<UbicacionInputDTO> inputs = CsvDaoMapper.map(file.getAbsolutePath(), UbicacionInputDTO.class);

            logger.debug("Se encontraron {} registros en el CSV para procesar.", inputs.size());

            inputs.forEach(this::crearUbicacionFija);

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Carga inicial de ubicaciones finalizada correctamente. Procesados {} registros. Tiempo: {} ms", inputs.size(), endTime);
        } catch (IOException e) {
            logger.error("Error crítico al cargar el archivo CSV de ubicaciones: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado durante la inicialización de ubicaciones: {}", e.getMessage(), e);
            throw e;
        }
    }

    public void crearUbicacionFija(UbicacionInputDTO dto) {
        try {
            Provincia provincia;
            if (provinciaRepository.existsByNombre(dto.getProvincia())) {
                provincia = provinciaRepository.findByNombre(dto.getProvincia());
            } else {
                provincia = new Provincia();
                provincia.setNombre(dto.getProvincia());
                provincia = provinciaRepository.save(provincia);
                logger.debug("Nueva Provincia creada: {}", provincia.getNombre());
            }

            Municipio municipio = null;
            if (dto.getMunicipio() != null) {
                municipio = municipioRepository.findByNombreAndProvincia_Codprovincia(
                        dto.getMunicipio(),
                        provincia.getCodprovincia()
                );

                if (municipio == null) {
                    municipio = new Municipio();
                    municipio.setNombre(dto.getMunicipio());
                    municipio.setProvincia(provincia);
                    municipio = municipioRepository.save(municipio);
                    logger.debug("Nuevo Municipio creado: {}", municipio.getNombre());
                }
            }

            if (dto.getCiudad() != null && municipio != null) {
                Ciudad ciudad = ciudadRepository.findByNombreAndMunicipio_Id(
                        dto.getCiudad(),
                        municipio.getId()
                );

                if (ciudad == null) {
                    ciudad = new Ciudad();
                    ciudad.setNombre(dto.getCiudad());
                    ciudad.setMunicipio(municipio);
                    ciudadRepository.save(ciudad);
                    logger.debug("Nueva Ciudad creada: {}", ciudad.getNombre());
                }
            }
        } catch (Exception e) {
            logger.error("Error al procesar ubicación fija: Provincia={}, Municipio={}, Ciudad={}. Error: {}",
                    dto.getProvincia(), dto.getMunicipio(), dto.getCiudad(), e.getMessage());
        }
    }

    public List<UbicacionFijaOutputDTO> findAllUbicacionesFijas() {
        logger.info("Solicitando listado completo de ubicaciones fijas.");
        long startTime = System.currentTimeMillis();

        List<Ciudad> ciudades = ciudadRepository.findAll();
        List<UbicacionFijaOutputDTO> result = ciudades.stream().map(this::ciudadAUbicacionFija).toList();

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Se recuperaron {} ubicaciones fijas. Tiempo: {} ms", result.size(), endTime);
        return result;
    }

    private UbicacionFijaOutputDTO ciudadAUbicacionFija(Ciudad ciudad) {
        UbicacionFijaOutputDTO dto = new UbicacionFijaOutputDTO();

        dto.setProvincia(ciudad.getMunicipio().getProvincia().getNombre());
        dto.setMunicipio(ciudad.getMunicipio().getNombre());
        dto.setCiudad(ciudad.getNombre());

        return dto;
    }

    @Override
    @Transactional
    public Ubicacion create(UbicacionInputDTO dto) {
        logger.info("Iniciando creación de nueva Ubicación dinámica. Lat: {}, Lon: {}", dto.getLatitud(), dto.getLongitud());
        long startTime = System.currentTimeMillis();

        if (dto == null) {
            logger.error("Intento de crear ubicación con DTO nulo.");
            throw new IllegalArgumentException("El DTO de ubicación no puede ser nulo");
        }

        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setAltura(dto.getAltura());
        ubicacion.setLatitud(dto.getLatitud());
        ubicacion.setCalle(dto.getCalle());
        ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null) {
            if (!provinciaRepository.existsByNombre(dto.getProvincia())) {
                logger.warn("Provincia no encontrada al crear ubicación: {}", dto.getProvincia());
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provinciaRepository.findByNombre(dto.getProvincia()));
        }

        if (dto.getMunicipio() != null) {
            if (!municipioRepository.existsByNombre(dto.getMunicipio())) {
                logger.warn("Municipio no encontrado al crear ubicación: {}", dto.getMunicipio());
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipioRepository.findByNombreAndProvincia_Codprovincia(dto.getMunicipio(), ubicacion.getProvincia().getCodprovincia()));
        }

        if (dto.getCiudad() != null) {
            if (!ciudadRepository.existsByNombre(dto.getCiudad())) {
                logger.warn("Ciudad no encontrada al crear ubicación: {}", dto.getCiudad());
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudadRepository.findByNombreAndMunicipio_Id(dto.getCiudad(), ubicacion.getMunicipio().getId()));
        }

        Ubicacion saved = ubicacionRepository.save(ubicacion);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Ubicación creada exitosamente con ID: {}. Tiempo: {} ms", saved.getId(), endTime);
        return saved;
    }

    @Override
    @Transactional
    public Ubicacion update(UUID id, UbicacionInputDTO dto) {
        logger.info("Solicitud de actualización para Ubicación ID: {}", id);
        long startTime = System.currentTimeMillis();

        Optional<Ubicacion> ubicacionOpt = ubicacionRepository.findById(id);
        Ubicacion ubicacion = ubicacionOpt.orElseThrow(() -> {
            logger.error("Error al actualizar: Ubicación ID {} no encontrada.", id);
            return new NotFoundException("No se encontró la ubicación con ID " + id);
        });

        if (dto.getAltura() != null) ubicacion.setAltura(dto.getAltura());
        if (dto.getLatitud() != null) ubicacion.setLatitud(dto.getLatitud());
        if (dto.getCalle() != null) ubicacion.setCalle(dto.getCalle());
        if (dto.getLongitud() != null) ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null) {
            if (!provinciaRepository.existsByNombre(dto.getProvincia())) {
                logger.warn("Provincia no encontrada durante actualización: {}", dto.getProvincia());
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provinciaRepository.findByNombre(dto.getProvincia()));
        }

        if (dto.getMunicipio() != null) {
            if (!municipioRepository.existsByNombre(dto.getMunicipio())) {
                logger.warn("Municipio no encontrado durante actualización: {}", dto.getMunicipio());
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipioRepository.findByNombreAndProvincia_Codprovincia(dto.getMunicipio(), ubicacion.getProvincia().getCodprovincia()));
        }

        if (dto.getCiudad() != null) {
            if (!ciudadRepository.existsByNombre(dto.getCiudad())) {
                logger.warn("Ciudad no encontrada durante actualización: {}", dto.getCiudad());
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudadRepository.findByNombreAndMunicipio_Id(dto.getCiudad(), ubicacion.getMunicipio().getId()));
        }

        Ubicacion updated = ubicacionRepository.save(ubicacion);

        long endTime = System.currentTimeMillis() - startTime;
        logger.info("Ubicación ID: {} actualizada correctamente. Tiempo: {} ms", id, endTime);
        return updated;
    }

    public List<String> getProvincias() {
        logger.debug("Consultando lista de provincias.");
        List<String> provincias = provinciaRepository.findAllNombres();
        logger.debug("Se encontraron {} provincias.", provincias.size());
        return provincias;
    }

    public List<String> getMunicipiosByProvincia(String nombreProvincia) {
        logger.debug("Consultando municipios para la provincia: {}", nombreProvincia);
        List<String> municipios = municipioRepository.findNombresByProvinciaNombre(nombreProvincia);
        logger.debug("Se encontraron {} municipios en {}.", municipios.size(), nombreProvincia);
        return municipios;
    }

    public List<String> getCiudadesByMunicipio(String nombreMunicipio) {
        logger.debug("Consultando ciudades para el municipio: {}", nombreMunicipio);
        List<String> ciudades = ciudadRepository.findNombresByMunicipioNombre(nombreMunicipio);
        logger.debug("Se encontraron {} ciudades en {}.", ciudades.size(), nombreMunicipio);
        return ciudades;
    }
}