package org.example.agregador.services.impl;

import lombok.extern.log4j.Log4j;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
@Import(ModelMapperConfig.class)

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionService coleccionService;
    @Autowired
    private IimportadorDeFuentes importadorDeFuentes;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public HechoOutputDTO findById(UUID id) {
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No se encontró el hecho con ID: " + id));
        return modelMapper.map(hecho, HechoOutputDTO.class);
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        return hechos.stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();
    }

    @Override
    public List<HechoOutputDTO> buscarPorTexto(String texto) {
        return hechoRepository.buscarPorTexto(texto).stream().map(h -> modelMapper.map(h, HechoOutputDTO.class)).toList();
    }
}
