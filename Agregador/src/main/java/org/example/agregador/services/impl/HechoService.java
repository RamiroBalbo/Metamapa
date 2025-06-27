package org.example.agregador.services.impl;

import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class HechoService implements IHechoService {

    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionService coleccionService;
    @Autowired
    private IimportadorDeFuentes importadorDeFuentes;

    @Override
    public HechoOutputDTO findById(UUID id) {
        Hecho hecho = hechoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hecho de id: " + id + " no encontrado"));
        return hechoOutputDTO(hecho);
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        Iterable<Hecho> iterable = hechoRepository.findAll();
        return StreamSupport.stream(iterable.spliterator(), false)
                .map(this::hechoOutputDTO)
                .collect(Collectors.toList());
    }

    private HechoOutputDTO hechoOutputDTO(Hecho hecho) {
        return getHechoOutputDTO(hecho);
    }

    @Scheduled(cron = "0 0 * * * *")
    public void actualizarHechos () {
        List<Hecho> hechosNuevos = importadorDeFuentes.traerHechosDeFuentes();      //TODO: verificar que los hechos de proxy, estatica y dinamica son nuevos
        hechoRepository.saveAll(hechosNuevos);

        coleccionService.updateAll(hechosNuevos);
    }

    //Algoritmos de consenso

    private void ejecutarAlgoritmoDeMultiplesMenciones(List<Hecho> hechos) {
        Map<String,List<Hecho>> agruparPorTitulo= hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo)); //listas agrupadas de hechos ordenado por mismo titulo

        for(List<Hecho> grupo:agruparPorTitulo.values()){
            Map<String, Set<Origen>> descripcionYorigen = new HashMap<>();

            for(Hecho hecho:grupo){
                descripcionYorigen.computeIfAbsent(hecho.getDescripcion(), desc->new HashSet<>()).add(hecho.getOrigen());
            } //    Busca la descripcion del grupo para saber si hay 1 o hay mas en hechos con mismo titulo

            if(descripcionYorigen.size()==1){ //hay una sola descripcion
                String descripcion = descripcionYorigen.keySet().iterator().next();
                Set<Origen> origenes = descripcionYorigen.get(descripcion); //Segun la descripcion, obtener las fuentes en donde tambien se repite/ creo que se puede hacer con titulo y origen tambien
                if(origenes.size()>=2){
                    grupo.stream().filter(h -> h.getDescripcion().equals(descripcion)).forEach(h->h.marcarConsenso(AlgoritmoDeConsenso.multiplesMenciones));
                } // a los hechos del grupo que cumplen con estas condiciones, les agrega el consenso
            }
        }
    }

    private void ejecutarAlgoritmoMayoriaSimple(List<Hecho> hechos) {
        Set<Origen> origenesTotales = new HashSet<>(Arrays.asList(Origen.values())); // da la cantidad de fuentes que tiene origen
        int total = origenesTotales.size();

        Map<String,List<Hecho>> agruparPorTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));

        for(List<Hecho> grupo:agruparPorTitulo.values()){
            Map<String, Set<Origen>> descripcionYorigen = new HashMap<>();

            for(Hecho hecho:grupo){
                descripcionYorigen.computeIfAbsent(hecho.getDescripcion(), desc->new HashSet<>()).add(hecho.getOrigen());
            }

            if(descripcionYorigen.size()==1){
                String descripcion = descripcionYorigen.keySet().iterator().next();
                Set<Origen> origenes = descripcionYorigen.get(descripcion);
                if(origenes.size() >= (total / 2)){
                    grupo.stream().filter(h -> h.getDescripcion().equals(descripcion)).forEach(h->h.marcarConsenso(AlgoritmoDeConsenso.mayoriaSimple));
                }
            }
        }
    }

    private void ejecutarAlgoritmoAbsoluto(List<Hecho> hechos) {
        Set<Origen> origenesTotales = new HashSet<>(Arrays.asList(Origen.values()));
        Map<String,List<Hecho>> agrupadosPoTitulo = hechos.stream().collect(Collectors.groupingBy(Hecho::getTitulo));
        for(List<Hecho> grupo:agrupadosPoTitulo.values()){
            Map<String, Set<Origen>> descripcionYorigen = new HashMap<>();
            for(Hecho hecho:grupo){
                descripcionYorigen.computeIfAbsent(hecho.getDescripcion(),d->new HashSet<>()).add(hecho.getOrigen());
            }
            if(descripcionYorigen.size()==1){
                String descripcion = descripcionYorigen.keySet().iterator().next();
                Set<Origen> origenes = descripcionYorigen.get(descripcion);
                if(origenes.containsAll(origenesTotales)){
                    grupo.stream().filter(h -> h.getDescripcion().equals(descripcion)).forEach(h->h.marcarConsenso(AlgoritmoDeConsenso.absoluta));
                }
            }
        }
    }

    @Scheduled(cron="0 0 1 * * *")
    public List<Hecho> ejecutarAlgoritmo() {
        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();
        if (hechos.isEmpty()) {
            throw new NotFoundException("El repositorio de hechos no contiene ninguno");
        }
        ejecutarAlgoritmoDeMultiplesMenciones(hechos);
        ejecutarAlgoritmoMayoriaSimple(hechos);
        ejecutarAlgoritmoAbsoluto(hechos);
        return null;
    }


    static HechoOutputDTO getHechoOutputDTO(Hecho hecho) {
        HechoOutputDTO hechoOutputDTO = new HechoOutputDTO();
        hechoOutputDTO.setId(hecho.getId());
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
