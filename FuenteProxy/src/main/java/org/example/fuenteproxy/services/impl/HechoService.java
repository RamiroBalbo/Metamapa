package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.output.HechoOutputDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import org.example.fuenteproxy.models.repositories.IHechoRepository;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.fuenteproxy.services.IHechoService;
import org.example.fuenteproxy.services.IMetaMapaService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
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

    public HechoService(IDesastresService desastreService,IMetaMapaService metamapaService,IHechoRepository repository){
        this.desastresService = desastreService;
        this.metaMapaService = metamapaService;
        this.hechoRepository = repository;
    }

    @Override
    public List<Hecho> obtenerHechosDeApis(){
        List<Hecho> lista = new ArrayList<>();
        lista.addAll(desastresService.getAllDesastresPaginados());
        lista.addAll(metaMapaService.getHechosWithFilters(null,null,null,null,null));
        return lista;
    }
    
    @Override
    public Mono<Void> reloadData(){
        return Flux.fromIterable(this.obtenerHechosDeApis()).flatMap(hecho ->{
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
    }



    @Override
    public List<HechoOutputDTO> obtenerHechosPersistidos() {
        List<Hecho> hechos= (List<Hecho>) hechoRepository.findAll();
        return hechos.stream().map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<HechoOutputDTO> getHechosWithFilters(String categoria,
                                                     ZonedDateTime fecha_reporte_desde,
                                                     ZonedDateTime fecha_reporte_hasta,
                                                     ZonedDateTime fecha_acontecimiento_desde,
                                                     ZonedDateTime fecha_acontecimiento_hasta) {
        List<Hecho> hechosFiltrados = metaMapaService.getHechosWithFilters(categoria, fecha_reporte_desde, fecha_reporte_hasta, fecha_acontecimiento_desde, fecha_acontecimiento_hasta);
        return hechosFiltrados.stream().
                map(hecho -> modelMapper.map(hecho, HechoOutputDTO.class)).
                collect(Collectors.toList());
    }
}
