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
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDAO.CsvDaoMapper;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Import({ModelMapperConfig.class, CsvDaoMapper.class})

@Service
public class UbicacionService implements IUbicacionService {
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
        Resource resource = resourceLoader.getResource("classpath:localidad_bahra.csv");
        File file = resource.getFile();
        List<UbicacionInputDTO> inputs = CsvDaoMapper.map(file.getAbsolutePath(), UbicacionInputDTO.class);
        inputs.forEach(this::crearUbicacionFija);
    }

    public void crearUbicacionFija(UbicacionInputDTO dto) {

        Provincia provincia;
        if (provinciaRepository.existsByNombre(dto.getProvincia())) {
            provincia = provinciaRepository.findByNombre(dto.getProvincia());
        } else {
            provincia = new Provincia();
            provincia.setNombre(dto.getProvincia());
            provincia = provinciaRepository.save(provincia);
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
            }
        }
    }

    public List<UbicacionFijaOutputDTO> findAllUbicacionesFijas() {
        List<Ciudad> ciudades = ciudadRepository.findAll();

        return ciudades.stream().map(this::ciudadAUbicacionFija).toList();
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

        System.out.println("Creando ubicacion con datos: " + dto.getLatitud() + ", " + dto.getLongitud());
            
        if (dto == null) {
            throw new IllegalArgumentException("El DTO de ubicación no puede ser nulo");
        }

        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setAltura(dto.getAltura());
        ubicacion.setLatitud(dto.getLatitud());
        ubicacion.setCalle(dto.getCalle());
        ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null) {
            if (!provinciaRepository.existsByNombre(dto.getProvincia())) {
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provinciaRepository.findByNombre(dto.getProvincia()));
        }
            
            
        if (dto.getMunicipio() != null) {
            if (!municipioRepository.existsByNombre(dto.getMunicipio())) {
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipioRepository.findByNombreAndProvincia_Codprovincia(dto.getMunicipio(), ubicacion.getProvincia().getCodprovincia()));
        }
            
            
        if (dto.getCiudad() != null) {
            if (!ciudadRepository.existsByNombre(dto.getCiudad())) {
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudadRepository.findByNombreAndMunicipio_Id(dto.getCiudad(), ubicacion.getMunicipio().getId()));
        }
        
        return ubicacionRepository.save(ubicacion);
    }


    @Override
    @Transactional
    public Ubicacion update(UUID id, UbicacionInputDTO dto) {

        Optional<Ubicacion> ubicacionOpt = ubicacionRepository.findById(id);
        Ubicacion ubicacion = ubicacionOpt.orElseThrow(() ->
                new NotFoundException("No se encontró la ubicación con ID " + id));

        if (dto.getAltura() != null) ubicacion.setAltura(dto.getAltura());
        if (dto.getLatitud() != null) ubicacion.setLatitud(dto.getLatitud());
        if (dto.getCalle() != null) ubicacion.setCalle(dto.getCalle());
        if (dto.getLongitud() != null) ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null) {
            if (!provinciaRepository.existsByNombre(dto.getProvincia())) {
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provinciaRepository.findByNombre(dto.getProvincia()));
        }

        if (dto.getMunicipio() != null) {
            if (!municipioRepository.existsByNombre(dto.getMunicipio())) {
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipioRepository.findByNombreAndProvincia_Codprovincia(dto.getMunicipio(), ubicacion.getProvincia().getCodprovincia()));
        }

        if (dto.getCiudad() != null) {
            if (!ciudadRepository.existsByNombre(dto.getCiudad())) {
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudadRepository.findByNombreAndMunicipio_Id(dto.getCiudad(), ubicacion.getMunicipio().getId()));
        }
    
        return ubicacionRepository.save(ubicacion);
    }

    public List<String> getProvincias() {
        return provinciaRepository.findAllNombres();
    }

    public List<String> getMunicipiosByProvincia(String nombreProvincia) {
        return municipioRepository.findNombresByProvinciaNombre(nombreProvincia);
    }

    public List<String> getCiudadesByMunicipio(String nombreMunicipio) {
        return ciudadRepository.findNombresByMunicipioNombre(nombreMunicipio);
    }


}