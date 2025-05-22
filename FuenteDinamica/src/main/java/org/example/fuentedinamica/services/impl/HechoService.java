package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOCreacion;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOModificacion;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.Contribuyente;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private MultimediaService multimediaService;

    @Override
    public HechoOutputDTO crear(HechoInputDTOCreacion dto) throws Exception {
        Hecho hecho = new Hecho();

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

    public HechoOutputDTO actualizar(HechoInputDTOModificacion dto) throws Exception {
        if (dto.getIdContribuyente() == null) {
            throw new Exception("El contribuyente no está registrado");
        }

        Hecho hecho = this.hechoRepository.findById(dto.getId());
        if (hecho == null) {
            throw new Exception("No existe el hecho con el id " + dto.getId());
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
