package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.inputDTOs.MultimediaInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.entities.Personas.Contribuyente;
import org.example.fuentedinamica.models.repositories.IContribuyenteRepository;
import org.example.fuentedinamica.models.repositories.IHechoRepository;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.models.repositories.impl.MultimediaRepository;
import org.example.fuentedinamica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IContribuyenteRepository contribuyenteRepository;

    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Autowired
    private MultimediaService multimediaService;

    @Override
    public HechoOutputDTO create(HechoInputDTO dto) throws Exception {
        //TODO: El problema es que solo compara con fuenteDinamica, quizas esto tambien se deberia hacer cuando agregador guarda los hechos en su base de datos
        Hecho hechoConMismoTitulo = hechoRepository.findByTitulo(dto.getTitulo());
        if (hechoConMismoTitulo != null) {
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
            Contribuyente contribuyente = contribuyenteRepository.findById(dto.getIdContribuyente());
            if (contribuyente == null) {
                throw new Exception("No se encontro el contribuyente con id " + dto.getIdContribuyente());
            }
            hecho.setContribuyente(contribuyente);
        }

        // Pasar un contenido multimedia es opcional
        if (dto.getMultimedia() != null) {
            MultimediaOutputDTO multimediaOutputDTO = this.multimediaService.create(dto.getMultimedia());
            Multimedia multimedia = multimediaRepository.findById(multimediaOutputDTO.getId());
            if (multimedia == null) {
                throw new Exception("No se encontro el contenido multimedia con id " + multimediaOutputDTO.getId());
            }
            hecho.setMultimedia(multimedia);
        }

        Hecho hechoConID = this.hechoRepository.save(hecho);
        if (hechoConID == null) {
            throw new Exception("Error al guardar el hecho");
        }

        // Seteo el id cuando lo guardo por eso lo recupero
        return hechoOutputDTO(hechoConID);
    }

    //TODO: En realidad en el findAll habria q usar filtros quizas, ver en un futuro
    @Override
    public List<HechoOutputDTO> findAll() throws Exception {
        List<Hecho> hechos = this.hechoRepository.findAll();
        if (hechos == null) {
            throw new Exception("No se encontraron hechos");
        }

        List<Hecho> hechosNuevos = hechos.stream()
                .filter(hecho -> hecho.getConsultado() == false)
                .peek(hecho -> hecho.setConsultado(true))
                .toList();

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
        if (hecho.getContribuyente() != null) hechoOutputDTO.setIdContribuyente(hecho.getContribuyente().getId());
        if (hecho.getMultimedia() != null) hechoOutputDTO.setIdMultimedia(hecho.getMultimedia().getId());

        return hechoOutputDTO;
    }
}
