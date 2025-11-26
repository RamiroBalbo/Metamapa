package org.example.fuentedinamica.services.impl;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import org.example.fuentedinamica.models.dtos.inputDTOs.UbicacionInputCSVDTO;
import org.example.fuentedinamica.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.UbicacionOutputDTO;
import org.example.fuentedinamica.models.entities.ubicacion.Ciudad;
import org.example.fuentedinamica.models.entities.ubicacion.Municipio;
import org.example.fuentedinamica.models.entities.ubicacion.Provincia;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;
import org.example.fuentedinamica.models.repositories.ICiudadRepository;
import org.example.fuentedinamica.models.repositories.IMunicipioRepository;
import org.example.fuentedinamica.models.repositories.IProvinciaRepository;
import org.example.fuentedinamica.models.repositories.IUbicacionRepository;
import org.example.fuentedinamica.services.IUbicacionService;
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
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Import(ModelMapperConfig.class)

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
        List<UbicacionInputCSVDTO> inputs = CsvDaoMapper.map(file.getAbsolutePath(), UbicacionInputCSVDTO.class);
        inputs.forEach(this::crearUbicacionFija);
    }

    private void crearUbicacionFija(UbicacionInputCSVDTO dto) {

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

    public Ubicacion create(UbicacionInputDTO dto) {

            
        if (dto == null) {
            throw new IllegalArgumentException("El DTO de ubicación no puede ser nulo");
        }

        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setAltura(dto.getAltura());
        ubicacion.setCalle(dto.getCalle());
        // ubicacion.setLatitud(dto.getLatitud());
        // ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null && !dto.getProvincia().isEmpty()) {
            Provincia provincia = provinciaRepository.findByNombre(dto.getProvincia());
            if (provincia == null) {
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provincia);
        } else {
            throw new ValidationException("La provincia es obligatoria");
        }


        if (dto.getMunicipio() != null && !dto.getMunicipio().isEmpty()) {
            Municipio municipio = municipioRepository.findByNombreAndProvincia_Codprovincia(dto.getMunicipio(), ubicacion.getProvincia().getCodprovincia());
            if (municipio == null) {
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipio);
        }


        if (dto.getCiudad() != null && !dto.getCiudad().isEmpty()) {
            Ciudad ciudad = ciudadRepository.findByNombreAndMunicipio_Id(dto.getCiudad(), ubicacion.getMunicipio().getId());
            if (ciudad == null) {
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudad);
        }

        return ubicacionRepository.save(ubicacion);
    }
}