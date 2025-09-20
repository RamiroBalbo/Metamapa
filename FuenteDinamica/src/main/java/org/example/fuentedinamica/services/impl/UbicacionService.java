package org.example.fuentedinamica.services.impl;

import jakarta.persistence.EntityNotFoundException;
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
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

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

    public void sincronizarUbicacionesFijas(){

        List<UbicacionInputDTO> ubicacionesFijas = WebClient.create("http://localhost:8085")//TODO: tener los urls de las fuentes en un config
                .get()
                .uri("/fija")
                .retrieve()
                .bodyToFlux(UbicacionInputDTO.class)
                .collectList()
                .block();

        if(ubicacionesFijas == null){
            throw new NotFoundException("No se encontraron ubicaciones fijas desde agregador");
        }
        ubicacionesFijas.forEach(this::crearUbicacionFija);

    }

    private void crearUbicacionFija(UbicacionInputDTO dto) {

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

    public UbicacionOutputDTO create(UbicacionInputDTO dto) {

            
        if (dto == null) {
            throw new IllegalArgumentException("El DTO de ubicación no puede ser nulo");
        }

        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setAltura(dto.getAltura());
        ubicacion.setCalle(dto.getCalle());
        // ubicacion.setLatitud(dto.getLatitud());
        // ubicacion.setLongitud(dto.getLongitud());

        if (dto.getProvincia() != null) {
            if (!provinciaRepository.existsByNombre(dto.getProvincia())) {
                throw new NotFoundException("No se encontró la provincia: " + dto.getProvincia());
            }
            ubicacion.setProvincia(provinciaRepository.findByNombre(dto.getProvincia()));
        } else {
            throw new ValidationException("La provincia es obligatoria");
        }
            
            
        if (dto.getMunicipio() != null) {
            if (!municipioRepository.existsByNombre(dto.getMunicipio())) {
                throw new NotFoundException("No se encontró el municipio: " + dto.getMunicipio());
            }
            ubicacion.setMunicipio(municipioRepository.findByNombre(dto.getMunicipio()));
        }
            
            
        if (dto.getCiudad() != null) {
            if (!ciudadRepository.existsByNombre(dto.getCiudad())) {
                throw new NotFoundException("No se encontró la ciudad: " + dto.getCiudad());
            }
            ubicacion.setCiudad(ciudadRepository.findByNombre(dto.getCiudad()));
        }
        
        Ubicacion savedUbicacion = ubicacionRepository.save(ubicacion);
        return modelDTO.map(savedUbicacion, UbicacionOutputDTO.class);
    }
}