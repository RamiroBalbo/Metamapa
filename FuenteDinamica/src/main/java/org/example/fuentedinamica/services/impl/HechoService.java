package org.example.fuentedinamica.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.UbicacionOutputDTO;
import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;
import org.example.fuentedinamica.models.repositories.*;
import org.example.fuentedinamica.services.IHechoService;
import org.example.fuentedinamica.services.IMultimediaService;
import org.example.fuentedinamica.services.IUbicacionService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.UnauthorizedException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Import(ModelMapperConfig.class)

@Service
public class HechoService implements IHechoService {

    @Autowired
    private ModelMapper modelDTO;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IPersonaRepository contribuyenteRepository;

    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Autowired
    private IMultimediaService multimediaService;

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private IUbicacionRepository ubicacionRepository;

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @Override
    public HechoOutputDTO create(UUID contribuyenteId, HechoInputDTO dto) throws Exception {
        if (hechoRepository.existsByTitulo(dto.getTitulo())) {
            throw new ConflictException("Ya existe un hecho creado con el mismo titulo");
        }

        Hecho hecho = new Hecho();

        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());

        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));

        if (contribuyenteId != null) {
            Optional<Persona> contribuyenteOpt = contribuyenteRepository.findById(contribuyenteId);
            Persona contribuyente = contribuyenteOpt.orElseThrow(() ->
                    new NotFoundException("No se encontró al contribuyente con id " + contribuyenteId));

            hecho.setContribuyente(contribuyente);
        }

        if (dto.getCategoria() != null) {
            Categoria categoria = categoriaRepository.findByTitulo(dto.getCategoria());
            if (categoria != null) {
                hecho.setCategoria(categoria);
            }

            // Si no existe la categoria, se crea
            categoria = new Categoria(dto.getCategoria());
            hecho.setCategoria(categoria);
            categoriaRepository.save(categoria);
        }

        if (dto.getInputUbicacion() != null) {
            UbicacionOutputDTO ubicacionOutputDTO = this.ubicacionService.create(dto.getInputUbicacion());

            // Busca la ubicacion que creo para referenciarla en el hecho
            Optional<Ubicacion> ubicacionOpt = ubicacionRepository.findById(ubicacionOutputDTO.getId());
            Ubicacion ubicacion = ubicacionOpt.orElseThrow(() ->
                    new NotFoundException("No se encontró la ubicación con id " + ubicacionOutputDTO.getId()));

            hecho.setUbicacion(ubicacion);
        }

        if (dto.getInputMultimedia() != null) {
            MultimediaOutputDTO multimediaOutputDTO = this.multimediaService.create(dto.getInputMultimedia());

            Optional<Multimedia> multimediaOpt = multimediaRepository.findById(multimediaOutputDTO.getId());
            Multimedia multimedia = multimediaOpt.orElseThrow(() ->
                    new NotFoundException("No se encontró el contenido multimedia con id " + multimediaOutputDTO.getId()));

            hecho.setMultimedia(multimedia);
        }

        this.hechoRepository.save(hecho);

        return modelDTO.map(hecho, HechoOutputDTO.class);
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        // Devuelve todos los hechos que no han sido consultados
        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();

        // Mapear cada Hecho a HechoOutputDTO
        return hechos.stream()
                .map(hecho -> {
                    HechoOutputDTO dto = modelDTO.map(hecho, HechoOutputDTO.class);

                    // Si el hecho tiene multimedia asociada, establecer el path
                    if (hecho.getMultimedia() != null) {
                        dto.setFilePath(hecho.getMultimedia().getFilePath());
                    }

                    // Si el hecho tiene contribuyente, establecer su ID
                    if (hecho.getContribuyente() != null) {
                        dto.setIdContribuyente(hecho.getContribuyente().getId());
                    }

                    // Si el hecho tiene categoría, establecer su título
                    if (hecho.getCategoria() != null) {
                        dto.setCategoria(hecho.getCategoria().getTitulo());
                    }

                    return dto;
                })
                .toList();
    }
}
