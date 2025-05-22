package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.enums.Estado;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private MultimediaService multimediaService;

    @Override
    public HechoOutputDTO create(HechoInputDTO dto) throws Exception {
        Hecho hecho = new Hecho();

        hecho.setEstado(Estado.Nuevo);

        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setCategoria(dto.getCategoria());
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        hecho.setLon(dto.getLon());
        hecho.setLat(dto.getLat());

        hecho.setFechaDeCarga(LocalDate.now());

        hecho.setIdContribuyente(dto.getIdContribuyente());

        // Pasar un contenido multimedia es opcional
        if (dto.getMultimedia() != null) {
            MultimediaOutputDTO multimedia = this.multimediaService.crear(dto.getMultimedia());
            hecho.setIdMultimedia(multimedia.getId());
        }

        this.hechoRepository.save(hecho);

        return hechoOutputDTO(hecho);
    }

    @Override
    public List<HechoOutputDTO> findAll() throws Exception {
        List<Hecho> hechos = this.hechoRepository.findAll();
        if (hechos == null) {
            throw new Exception("No se encontraron hechos");
        }

        return hechos.stream().map(this::hechoOutputDTO).toList();
    }

    //TODO: En realidad habria q usar filtros, pero todavia no esta en el enunciado
    @Override
    public List<HechoOutputDTO> findAllNew() throws Exception {
        List<Hecho> hechos = this.hechoRepository.findAll();
        if (hechos == null) {
            throw new Exception("No se encontraron hechos");
        }

        List<Hecho> hechosNuevos = hechos.stream()
                .filter(hecho -> hecho.getEstado() == Estado.Nuevo)
                .peek(hecho -> hecho.setEstado(Estado.Consultado))
                .toList();

        //TODO: Falta crear el cambioEstado
        return hechosNuevos.stream().map(this::hechoOutputDTO).toList();
    }

    @Override
    public HechoOutputDTO update(UUID id, HechoInputDTO dto) throws Exception {
        if (dto.getIdContribuyente() == null) {
            throw new Exception("El contribuyente no está registrado");
        }

        Hecho hecho = this.hechoRepository.findById(id);
        if (hecho == null) {
            throw new Exception("No existe el hecho con el id " + id);
        }

        if (!hecho.esValidoModificarlo()) {
            throw new Exception("Ya se paso el tiempo de validez para modificar");
        }

        if (dto.getTitulo() != null) hecho.setTitulo(dto.getTitulo());
        if (dto.getDescripcion() != null) hecho.setDescripcion(dto.getDescripcion());
        if (dto.getCategoria() != null) hecho.setCategoria(dto.getCategoria());
        if (dto.getFechaDelAcontecimiento() != null) hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        if (dto.getLon() != null) hecho.setLon(dto.getLon());
        if (dto.getLat() != null) hecho.setLat(dto.getLat());
        //TODO: quizas hacer que se pueda actualizar contenido multimedia. Tendria que agregar un update en MultimediaService.

        hechoRepository.update(hecho);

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
        hechoOutputDTO.setIdContribuyente(hecho.getIdContribuyente());
        hechoOutputDTO.setIdMultimedia(hecho.getIdMultimedia());

        return hechoOutputDTO;
    }
}
