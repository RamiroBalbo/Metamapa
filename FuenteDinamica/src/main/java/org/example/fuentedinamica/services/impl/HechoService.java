package org.example.fuentedinamica.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.repositories.IPersonaRepository;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IPersonaRepository contribuyenteRepository;

    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Autowired
    private MultimediaService multimediaService;

    @Override
    public HechoOutputDTO create(HechoInputDTO dto) throws Exception {
        //TODO: El problema es que solo compara con fuenteDinamica, quizas esto tambien se deberia hacer cuando agregador guarda los hechos en su base de datos
        if (hechoRepository.existsByTitulo(dto.getTitulo())) {
            throw new Exception("Ya existe un hecho creado con el mismo titulo");
        }

        Hecho hecho = new Hecho();

        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setCategoria(dto.getCategoria());
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        hecho.setLon(dto.getLon());
        hecho.setLat(dto.getLat());

        hecho.setFechaDeCarga(LocalDate.now());

        if (dto.getIdContribuyente() != null) {
            Optional<Persona> contribuyenteOpt = contribuyenteRepository.findById(dto.getIdContribuyente());
            Persona contribuyente = contribuyenteOpt.orElseThrow(() ->
                    new EntityNotFoundException("No se encontro el contribuyente con id " + dto.getIdContribuyente()));

            hecho.setContribuyente(contribuyente);
        }

        if (dto.getInputMultimedia() != null) {
            MultimediaOutputDTO multimediaOutputDTO = this.multimediaService.create(dto.getInputMultimedia());

            Optional<Multimedia> multimediaOpt = multimediaRepository.findById(multimediaOutputDTO.getId());
            Multimedia multimedia = multimediaOpt.orElseThrow(() ->
                    new EntityNotFoundException("No se encontro el contenido multimedia con id " + multimediaOutputDTO.getId()));

            hecho.setMultimedia(multimedia);
        }

        this.hechoRepository.save(hecho);

        // Se supone q luego de hacer el save stea el id en el objeto, aparte de setarlo guardalo en la BD
        return hechoOutputDTO(hecho);
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        // Devuelve todos los hechos que no han sido consultados
        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();

        return hechos.stream().map(this::hechoOutputDTO).toList();
    }

    @Override
    public HechoOutputDTO update(UUID id, HechoInputDTO dto) throws Exception {
        //TODO: Quizas esta validacion en un futuro no sea necesaria
        if (dto.getIdContribuyente() == null) {
            throw new Exception("El contribuyente no está registrado");
        }

        Optional<Hecho> hechoOpt = this.hechoRepository.findById(id);
        Hecho hecho = hechoOpt.orElseThrow(() ->
                new EntityNotFoundException("No existe el hecho con el id " + id));

        if (!hecho.modificacionPermitida()) {
            throw new Exception("Ya se paso el tiempo de validez para modificar");
        }

        if (dto.getTitulo() != null) hecho.setTitulo(dto.getTitulo());
        if (dto.getDescripcion() != null) hecho.setDescripcion(dto.getDescripcion());
        if (dto.getCategoria() != null) hecho.setCategoria(dto.getCategoria());
        if (dto.getFechaDelAcontecimiento() != null) hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        if (dto.getLon() != null) hecho.setLon(dto.getLon());
        if (dto.getLat() != null) hecho.setLat(dto.getLat());
        //TODO: quizas hacer que se pueda actualizar contenido multimedia. Tendria que agregar un update en MultimediaService.

        // Entiendo q el save hace un update se detecta que ya existe un hecho con el mismo id
        hechoRepository.save(hecho);

        return hechoOutputDTO(hecho);
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        HechoOutputDTO hechoOutputDTO = new HechoOutputDTO();
        hechoOutputDTO.setId(hecho.getId());
        hechoOutputDTO.setTitulo(hecho.getTitulo());
        hechoOutputDTO.setDescripcion(hecho.getDescripcion());
        hechoOutputDTO.setCategoria(hecho.getCategoria());
        hechoOutputDTO.setFechaDeCarga(hecho.getFechaDeCarga());
        hechoOutputDTO.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        hechoOutputDTO.setLat(hecho.getLat());
        hechoOutputDTO.setLon(hecho.getLon());
        if (hecho.getContribuyente() != null) hechoOutputDTO.setIdContribuyente(hecho.getContribuyente().getId());
        if (hecho.getMultimedia() != null) hechoOutputDTO.setIdMultimedia(hecho.getMultimedia().getId());

        return hechoOutputDTO;
    }
}
