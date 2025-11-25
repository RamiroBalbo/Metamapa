package org.example.fuentedinamica.services.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.fuentedinamica.models.dtos.inputDTOs.HechoInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.UbicacionOutputDTO;
import org.example.fuentedinamica.models.entities.Categoria;
import org.example.fuentedinamica.models.entities.Hecho;
import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;
import org.example.fuentedinamica.models.repositories.*;
import org.example.fuentedinamica.services.IHechoService;
import org.example.fuentedinamica.services.IUbicacionService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Import(ModelMapperConfig.class)
@Service
public class HechoService implements IHechoService {

    @Autowired
    private ModelMapper modelDTO;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IPersonaRepository contribuyenteRepository;

    @Autowired
    private IUbicacionService ubicacionService;

    @Autowired
    private IUbicacionRepository ubicacionRepository;

    @Autowired
    private ICategoriaRepository categoriaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final Logger logger = LoggerFactory.getLogger(HechoService.class);

    @Transactional
    @Override
    public UUID create(HechoInputDTO dto) throws Exception {
        logger.debug("Iniciando creacion de un Hecho: '{}'", dto.getTitulo());
        long startTime = System.currentTimeMillis();
        Hecho hecho = new Hecho();
        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
        hecho.setMultimediaPaths(dto.getMultimediaPaths() != null ? dto.getMultimediaPaths() : List.of());

        if(dto.getContribuyente()!= null && dto.getContribuyente().getUsuarioId() != null){

            UUID contribuyenteId = dto.getContribuyente().getUsuarioId();
            Optional<Persona> optContribuyente = contribuyenteRepository.findById(contribuyenteId);
            Persona contribuyente;

            if (optContribuyente.isPresent()) {
                logger.debug("Contribuyente existente encontrado: {}", contribuyenteId);
                contribuyente = optContribuyente.get();
            } else {
                logger.info("Contribuyente no existe localmente. Registrando nuevo contribuyente: {}", contribuyenteId);
                contribuyente = new Persona();
                contribuyente.setId(contribuyenteId);
                contribuyente.setRol(dto.getContribuyente().getRol());
                contribuyente.setApellido(dto.getContribuyente().getApellido());
                contribuyente.setNombre(dto.getContribuyente().getNombre());
                contribuyente = contribuyenteRepository.save(contribuyente);
            }
            hecho.setContribuyente(contribuyente);
        } else {
            hecho.setContribuyente(null);
        }

        if (dto.getCategoria() != null) {
            Categoria categoria = categoriaRepository.findByNombre(dto.getCategoria());
            if (categoria == null) {
                logger.error("Error: Categoría no encontrada '{}'", dto.getCategoria());
                throw new NotFoundException("No se encontró la categoria: " + dto.getCategoria());
            }
            hecho.setCategoria(categoria);
        }

        if (dto.getUbicacion() != null) {
            Ubicacion ubicacion = ubicacionService.create(dto.getUbicacion());
            if (ubicacion == null) {
                logger.error("Error crítico: El servicio de ubicación devolvió null para {}", dto.getUbicacion());
                throw new RuntimeException("No se pudo crear la ubicación");
            }
            hecho.setUbicacion(ubicacion);
        }
        hechoRepository.save(hecho);
        long endTime = System.currentTimeMillis()-startTime;
        logger.info("Hecho creado correctamente, Hecho ID. ID: {}. Tiempo: {}", hecho.getId(), endTime);
        return hecho.getId();
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        logger.debug("Consultando DB para hechos no consultados.");
        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();
        hechos.forEach(h -> h.setConsultado(true));
        this.hechoRepository.saveAll(hechos);

        if (!hechos.isEmpty()) {
            logger.info("Encontrados {} hechos nuevos. Marcando como consultados.", hechos.size());
            hechos.forEach(h -> h.setConsultado(true));
            this.hechoRepository.saveAll(hechos);
        } else {
            logger.debug("No hay hechos nuevos para reportar.");
        }
        return hechos.stream()
                .map(this::convertirAHechoOutputDTO)
                .toList();
    }

    private HechoOutputDTO convertirAHechoOutputDTO(Hecho hecho) {
        HechoOutputDTO dto = modelDTO.map(hecho, HechoOutputDTO.class);

        if (hecho.getContribuyente() != null) {
            dto.setIdContribuyente(hecho.getContribuyente().getId());
        }
        if (hecho.getCategoria() != null) {
            dto.setCategoria(hecho.getCategoria().getNombre());
        }
        if (hecho.getUbicacion() != null) {
            UbicacionOutputDTO ubicacionDTO = getUbicacionOutputDTO(hecho);
            dto.setUbicacionDTO(ubicacionDTO);
        }
        return dto;
    }

    private static UbicacionOutputDTO getUbicacionOutputDTO(Hecho hecho) {
        UbicacionOutputDTO ubicacionDTO = new UbicacionOutputDTO();
        Ubicacion ubicacion = hecho.getUbicacion();

        ubicacionDTO.setId(ubicacion.getId());
        ubicacionDTO.setLatitud(ubicacion.getLatitud());
        ubicacionDTO.setLongitud(ubicacion.getLongitud());
        ubicacionDTO.setCalle(ubicacion.getCalle());
        ubicacionDTO.setAltura(ubicacion.getAltura());

        // Mapear provincia
        if (ubicacion.getProvincia() != null) {
            ubicacionDTO.setProvincia(ubicacion.getProvincia().getNombre());
        }

        // Mapear municipio
        if (ubicacion.getMunicipio() != null) {
            ubicacionDTO.setMunicipio(ubicacion.getMunicipio().getNombre());
        }

        // Mapear ciudad
        if (ubicacion.getCiudad() != null) {
            ubicacionDTO.setCiudad(ubicacion.getCiudad().getNombre());
        }
        return ubicacionDTO;
    }


}
