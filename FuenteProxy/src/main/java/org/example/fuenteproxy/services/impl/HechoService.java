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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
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



    @Scheduled(cron = "0 0 1 * * *")
    public void obtenerMasHechosDeApis() {
        // 1️⃣ Traemos todos los hechos desde la API
        List<Hecho> listaHechos = new ArrayList<>(desastresService.getAllDesastresPaginados());
        listaHechos.forEach(hecho -> hecho.setConsultado(true));

        logger.info("Se recibieron {} hechos desde la API externa.", listaHechos.size());

        // 2️⃣ Filtramos duplicados dentro de la misma lista (por título)
        List<Hecho> hechosSinDuplicadosInternos = listaHechos.stream()
                .filter(h -> h.getTitulo() != null && !h.getTitulo().isBlank())
                .collect(Collectors.toMap(
                        Hecho::getTitulo,   // usamos el título como clave
                        h -> h,             // valor: el propio hecho
                        (h1, h2) -> h1      // si hay duplicado, nos quedamos con el primero
                ))
                .values()
                .stream()
                .toList();

        logger.info("Después de eliminar duplicados internos: {} hechos únicos.", hechosSinDuplicadosInternos.size());

        // 3️⃣ (Opcional) Filtrar los que ya existen en la BD
        // Esto evita errores de constraint UNIQUE si el título está repetido en la base
        List<String> titulosExistentes = hechoRepository.findAllTitulos();

        List<Hecho> hechosNuevos = hechosSinDuplicadosInternos.stream()
                .filter(h -> !titulosExistentes.contains(h.getTitulo()))
                .toList();

        logger.info("Hechos nuevos para insertar: {}.", hechosNuevos.size());

        // 4️⃣ Guardamos los hechos nuevos
        if (!hechosNuevos.isEmpty()) {
            hechoRepository.saveAll(hechosNuevos);
            logger.info("Se guardaron {} hechos nuevos correctamente.", hechosNuevos.size());
        } else {
            logger.info("No se encontraron hechos nuevos para guardar.");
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

        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();
        hechos.forEach(h -> h.setConsultado(true));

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
