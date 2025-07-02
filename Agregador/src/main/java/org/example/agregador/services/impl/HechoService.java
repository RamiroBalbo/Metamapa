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

    // Actualiza HechoRepository
    @Scheduled(cron = "0 0 * * * *")
    public void actualizarHechos () {
        List<Hecho> hechosNuevos = importadorDeFuentes.traerHechosDeFuentes();
        hechoRepository.saveAll(hechosNuevos);

        coleccionService.actualizarHechosDeColecciones(hechosNuevos);
    }

    @Scheduled(cron="0 0 1 * * *")
    public void ejecutarAlgoritmo() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        hechos.forEach(hecho -> hecho.limpiarConsenso());
        hechoRepository.saveAll(hechos);

        ejecutarAlgoritmoDeMultiplesMenciones(hechos);
        ejecutarAlgoritmoMayoriaSimple(hechos);
        ejecutarAlgoritmoAbsoluto(hechos);

        hechoRepository.saveAll(hechos);
    }

    // Algoritmos de consenso

    private void aplicarAlgoritmoDeConsenso(List<Hecho> hechos, Predicate<List<Hecho>> condicion, AlgoritmoDeConsenso algoritmo) {
        Map<String, List<Hecho>> agrupadosPorTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));

        for (List<Hecho> grupo : agrupadosPorTitulo.values()) {
            if (condicion.test(grupo)) {
                grupo.forEach(hecho -> hecho.marcarConsenso(algoritmo));
            }
        }
    }

    public void ejecutarAlgoritmoDeMultiplesMenciones(List<Hecho> hechos) {
        aplicarAlgoritmoDeConsenso(
                hechos,
                grupo -> {
                    Set<Hecho> setHechos = new HashSet<>(grupo);
                    Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                    return setHechos.size() == 1 && origenes.size() >= 2;
                },
                AlgoritmoDeConsenso.multiplesMenciones
        );
    }

    public void ejecutarAlgoritmoMayoriaSimple(List<Hecho> hechos) {
        Set<Origen> origenesTotales = EnumSet.allOf(Origen.class);
        int total = origenesTotales.size();
        int minimo = (int) Math.ceil(total / 2.0);

        aplicarAlgoritmoDeConsenso(hechos,grupo ->
                {
                    Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                    return origenes.size() >= minimo;
                },
                AlgoritmoDeConsenso.mayoriaSimple
        );
    }

    public void ejecutarAlgoritmoAbsoluto(List<Hecho> hechos) {
        Set<Origen> origenesTotales = EnumSet.allOf(Origen.class);

        aplicarAlgoritmoDeConsenso(
                hechos,grupo ->
                {
                    Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                    return origenes.containsAll(origenesTotales);
                },
                AlgoritmoDeConsenso.absoluta
        );
    }
}
