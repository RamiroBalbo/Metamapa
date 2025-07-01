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

        ejecutarAlgoritmoDeMultiplesMenciones(hechos);
        ejecutarAlgoritmoMayoriaSimple(hechos);
        ejecutarAlgoritmoAbsoluto(hechos);
    }

    // Algoritmos de consenso

    private void ejecutarAlgoritmoDeMultiplesMenciones(List<Hecho> hechos) {
        Map<String,List<Hecho>> agruparPorTitulo= hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo)); //listas agrupadas de hechos ordenado por mismo titulo

        for(List<Hecho> grupo:agruparPorTitulo.values()){
            Set<Hecho> setHechos = new HashSet<>(grupo);

            if(setHechos.size()==1){
                Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
                if(origenes.size()>=2){
                    grupo.forEach(hecho-> hecho.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones));
                } // a los hechos del grupo que cumplen con estas condiciones, les agrega el consenso
            }
        }
    }

    private void ejecutarAlgoritmoMayoriaSimple(List<Hecho> hechos) {
        Set<Origen> origenesTotales = new HashSet<>(Arrays.asList(Origen.values())); // da la cantidad de fuentes que tiene origen
        int total = origenesTotales.size();

        Map<String,List<Hecho>> agruparPorTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));

        for(List<Hecho> grupo:agruparPorTitulo.values()){
            Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
            if(origenes.size() >= (total / 2)){
                grupo.forEach(hecho-> hecho.marcarConsenso(AlgoritmoDeConsenso.mayoriaSimple));
            }
        }
    }

    private void ejecutarAlgoritmoAbsoluto(List<Hecho> hechos) {
        Set<Origen> origenesTotales = new HashSet<>(Arrays.asList(Origen.values()));

        Map<String,List<Hecho>> agrupadosPoTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));
        for(List<Hecho> grupo:agrupadosPoTitulo.values()){
            Set<Origen> origenes = grupo.stream().map(Hecho::getOrigen).collect(Collectors.toSet());
            if(origenes.containsAll(origenesTotales)){
                grupo.forEach(hecho-> hecho.marcarConsenso(AlgoritmoDeConsenso.absoluta));
            }
        }
    }
}
