package org.example.fuentedinamica.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.repositories.IPersonaRepository;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.services.IHechoService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.UnauthorizedException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
    private MultimediaService multimediaService;

    @Override
    public HechoOutputDTO create(UUID contribuyenteId, HechoInputDTO dto) throws Exception {
        if (hechoRepository.existsByTitulo(dto.getTitulo())) {
            throw new ConflictException("Ya existe un hecho creado con el mismo titulo");
        }

        Hecho hecho = new Hecho();

        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setCategoria(new Categoria(dto.getCategoria()));
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        hecho.getUbicacion().setLongitud(dto.getLon());
        hecho.getUbicacion().setLatitud(dto.getLat());

        hecho.setFechaDeCarga(LocalDate.now());

        if (contribuyenteId != null) {
            Optional<Persona> contribuyenteOpt = contribuyenteRepository.findById(contribuyenteId);
            Persona contribuyente = contribuyenteOpt.orElseThrow(() ->
                    new NotFoundException("No se encontró al contribuyente con id " + contribuyenteId));

            hecho.setContribuyente(contribuyente);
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

        return hechos.stream().map(hecho -> modelDTO.map(hecho, HechoOutputDTO.class)).toList();
    }

    @Override
    public HechoOutputDTO update(UUID id, UUID contribuyenteId, HechoInputDTO dto) throws Exception {
        //TODO: Quizas esta validacion en un futuro no sea necesaria
        if (contribuyenteId == null) {
            throw new UnauthorizedException("No podés realizar esta operación como visualizador");
        }

        Optional<Persona> contribuyenteOpt = contribuyenteRepository.findById(contribuyenteId);
        contribuyenteOpt.orElseThrow(() ->
                new NotFoundException("No se encontró al contribuyente con ID: " + contribuyenteId +
                        ". Debe registrarse"));


        Optional<Hecho> hechoOpt = this.hechoRepository.findById(id); //TODO: ACA ESTAS SUPONIENDO QUE TIENE UNA ID, PERO NUNCA SE SETEA
        Hecho hecho = hechoOpt.orElseThrow(() ->
                new EntityNotFoundException("No se encontró el hecho con ID " + id));

        if (!hecho.modificacionPermitida()) {
            throw new ConflictException("Ya se paso el tiempo de validez para modificar");
        }

        if (dto.getTitulo() != null) hecho.setTitulo(dto.getTitulo());
        if (dto.getDescripcion() != null) hecho.setDescripcion(dto.getDescripcion());
        if (dto.getCategoria() != null) hecho.setCategoria(new Categoria(dto.getCategoria()));
        if (dto.getFechaDelAcontecimiento() != null) hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        if (dto.getLon() != null) hecho.getUbicacion().setLongitud(dto.getLon());
        if (dto.getLat() != null) hecho.getUbicacion().setLatitud(dto.getLat());
        //TODO: quizas hacer que se pueda actualizar contenido multimedia. Tendria que agregar un update en MultimediaService.

        // Entiendo q el save hace un update se detecta que ya existe un hecho con el mismo id
        hechoRepository.save(hecho);

        return modelDTO.map(hecho, HechoOutputDTO.class);
    }
}
