package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOCreacion;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTOModificacion;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Origen;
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
    private IContribuyenteRepository contribuyenteRepository;

    @Override
    public HechoOutputDTO crear(HechoInputDTOCreacion hechoInputDTO) throws Exception {
        var hecho = new Hecho();

        hecho.setTitulo(hechoInputDTO.getTitulo());
        hecho.setDescripcion(hechoInputDTO.getDescripcion());
        hecho.setCategoria(hechoInputDTO.getCategoria());
        hecho.setFechaDelAcontecimiento(hechoInputDTO.getFechaDelAcontecimiento());
        hecho.setLon(hechoInputDTO.getLon());
        hecho.setLat(hechoInputDTO.getLat());

        hecho.setFechaDeCarga(LocalDate.now());
        hecho.setOrigen(Origen.contribuyente);

        var contribuyente = this.contribuyenteRepository.findById(hechoInputDTO.getIdContribuyente());
        if (contribuyente == null) {
            throw new Exception("No existe el contribuyente con el id " + hechoInputDTO.getIdContribuyente());
        }
        hecho.setContribuyente(contribuyente);

        this.hechoRepository.save(hecho);

        return hechoOutputDTO(hecho);
    }

    public HechoOutputDTO actualizar(HechoInputDTOModificacion hechoInputDTO) throws Exception {
        var hecho = this.hechoRepository.findById(hechoInputDTO.getId());
        if (hecho == null) {
            throw new Exception("No existe el hecho con el id " + hechoInputDTO.getId());
        }

        if (!hecho.esValidoModificarlo()) {
            throw new Exception("Ya se paso el tiempo de validez para modificar");
        }

        hecho.setTitulo(hechoInputDTO.getTitulo());
        hecho.setDescripcion(hechoInputDTO.getDescripcion());
        hecho.setCategoria(hechoInputDTO.getCategoria());
        hecho.setFechaDelAcontecimiento(hechoInputDTO.getFechaDelAcontecimiento());
        hecho.setLon(hechoInputDTO.getLon());
        hecho.setLat(hechoInputDTO.getLat());

        return hechoOutputDTO(hecho);
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        HechoOutputDTO hechoOutputDTO = new HechoOutputDTO();
        hechoOutputDTO.setId(hecho.getId());
        hechoOutputDTO.setIdContribuyente(hecho.getContribuyente().getId());
        hechoOutputDTO.setTitulo(hecho.getTitulo());
        hechoOutputDTO.setDescripcion(hecho.getDescripcion());
        hechoOutputDTO.setCategoria(hecho.getCategoria());
        hechoOutputDTO.setFechaDeCarga(hecho.getFechaDeCarga());
        hechoOutputDTO.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        hechoOutputDTO.setLat(hecho.getLat());
        hechoOutputDTO.setLon(hecho.getLon());
        hechoOutputDTO.setOrigen(hecho.getOrigen());

        return hechoOutputDTO;
    }
}
