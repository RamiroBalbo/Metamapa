package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import org.example.fuenteproxy.models.repositories.IHechoRepository;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IHechoService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import jakarta.persistence.EntityExistsException;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

import java.util.UUID;
import java.util.stream.Collectors;

@Import(ModelMapperConfig.class)
@Service
public class HechoService implements IHechoService {
    private static final Logger logger = LoggerFactory.getLogger(HechoService.class);

    @Autowired
    private IDesastresService desastresService;
    @Autowired
    private IMetaMapaService metaMapaService;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;


    public void obtenerMasHechosDeApis(){
        List<Hecho> lista = new ArrayList<>();
        lista.addAll(desastresService.getAllDesastresPaginados());
        //lista.addAll(metaMapaService.getHechosWithFilters(null,null,null,null,null));
        /*
        TODO: METAMAPA SE TIENE QUE COMUNICAR CON AGREGADOR DE OTRA INSTANCIA DE METAMAPA, Y TIENE QUE USAR AUTORIZACION ETC.
        POR AHORA USAMOS SOLO DESASTRES DE LA CATEDRA, CUANDO PROGRAMEMOS EL USO DE AUTORIZACION EN AGREGADOR METEMOS ESTO TAMBIEN
         */

        for(Hecho hecho:lista){
            try {
                hechoRepository.save(hecho);
            } catch (DataIntegrityViolationException e) {
                // Los duplicados los ignoro (se guia por el titulo), no borremos este comentario por las dudas.
                logger.info("Hecho ya existente: {}", hecho.getId());
            }
        }
    }

    public void deleteHechoById(UUID id) {
        if (!hechoRepository.existsById(id)) {
            throw new NotFoundException("El hecho con id " + id + " no existe");
        }
        hechoRepository.deleteById(id);
    }

    public HechoOutputDTO getHechoById(UUID id){
        Hecho hecho = hechoRepository.findById(id).orElseThrow(()->new NotFoundException("El hecho con id " + id + " no existe"));
        return modelMapper.map(hecho, HechoOutputDTO.class);
    }
/*
    public Mono<Void> reloadData(){
        return Flux.fromIterable(this.obtenerMasHechosDeApis()).flatMap(hecho ->{
            if(hechoRepository.existsById(hecho.getId())){
                return Mono.empty();
            }else{
                hechoRepository.save(hecho);
                return Mono.empty();
            }
        }).onErrorResume(e-> {
            logger.error("Error al actualizar el hecho:{}", e.getMessage());
            return Mono.empty();
        }).then();
    }   //TODO: Nose si sacar esto o que onda
*/


    public List<HechoOutputDTO> obtenerHechosPersistidos() {
        List<Hecho> hechos= (List<Hecho>) hechoRepository.findAll();
        return hechos.stream().map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .collect(Collectors.toList());
    }



    public List<HechoOutputDTO> getHechosWithFilters(String categoria,
                                                     ZonedDateTime fecha_reporte_desde,
                                                     ZonedDateTime fecha_reporte_hasta,
                                                     ZonedDateTime fecha_acontecimiento_desde,
                                                     ZonedDateTime fecha_acontecimiento_hasta) {

        List<Hecho> hechos = (List<Hecho>) hechoRepository.findAll();

        if (categoria != null) {
            hechos = hechos.stream()
                    .filter(h -> h.getCategoria().equals(categoria))
                    .collect(Collectors.toList());
        }

        if (fecha_reporte_desde != null) {
            hechos = hechos.stream()
                    .filter(h -> h.getFechaCarga().isAfter(fecha_reporte_desde) || h.getFechaCarga().equals(fecha_reporte_desde))
                    .collect(Collectors.toList());
        }

        if (fecha_reporte_hasta != null) {
            hechos = hechos.stream()
                    .filter(h -> h.getFechaCarga().isBefore(fecha_reporte_hasta) || h.getFechaCarga().equals(fecha_reporte_hasta))
                    .collect(Collectors.toList());
        }

        if (fecha_acontecimiento_desde != null) {
            hechos = hechos.stream()
                    .filter(h -> h.getFechaAcontecimiento().isAfter(fecha_acontecimiento_desde) || h.getFechaAcontecimiento().equals(fecha_acontecimiento_desde))
                    .collect(Collectors.toList());
        }

        if (fecha_acontecimiento_hasta != null) {
            hechos = hechos.stream()
                    .filter(h -> h.getFechaAcontecimiento().isBefore(fecha_acontecimiento_hasta) || h.getFechaAcontecimiento().equals(fecha_acontecimiento_hasta))
                    .collect(Collectors.toList());
        }

        return hechos.stream()
                .map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .collect(Collectors.toList());
    }
}
