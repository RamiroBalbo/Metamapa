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

    @Transactional
    @Override
    public UUID create(HechoInputDTO dto) throws Exception {

        Hecho hecho = new Hecho();
        hecho.setTitulo(dto.getTitulo());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setFechaDelAcontecimiento(dto.getFechaDelAcontecimiento());
        hecho.setFechaDeCarga(ZonedDateTime.now(ZoneId.of("UTC")));
        hecho.setMultimediaPaths(dto.getMultimediaPaths() != null ? dto.getMultimediaPaths() : List.of());

        UUID contribuyenteId = dto.getContribuyente().getUsuarioId();

        Optional<Persona> optContribuyente = contribuyenteRepository.findById(contribuyenteId);
        Persona contribuyente;

        if (optContribuyente.isPresent()) {
            contribuyente = optContribuyente.get();
        } else {
            contribuyente = new Persona();
            contribuyente.setId(contribuyenteId);
            contribuyente.setRol(dto.getContribuyente().getRol());
            contribuyente.setApellido(dto.getContribuyente().getApellido());
            contribuyente.setNombre(dto.getContribuyente().getNombre());
            contribuyente = entityManager.merge(contribuyente);
        }
        hecho.setContribuyente(contribuyente);

        if (dto.getCategoria() != null) {
            Categoria categoria = categoriaRepository.findByNombre(dto.getCategoria());
            if (categoria == null) {
                throw new NotFoundException("No se encontró la categoria: " + dto.getCategoria());
            }
            hecho.setCategoria(categoria);
        }

        if (dto.getUbicacion() != null) {
            Ubicacion ubicacion = ubicacionService.create(dto.getUbicacion());
            if (ubicacion == null) {
                throw new NotFoundException("No se pudo crear la ubicación");
            }
            hecho.setUbicacion(ubicacion);
        }
        hechoRepository.saveAndFlush(hecho);
        return hecho.getId();
    }

    @Override
    public List<HechoOutputDTO> findAll() {
        // Devuelve todos los hechos que no han sido consultados
        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();
        hechos.forEach(h -> h.setConsultado(true));
        this.hechoRepository.saveAll(hechos);

        // Mapear cada Hecho a HechoOutputDTO
        return hechos.stream()
                .map(this::convertirAHechoOutputDTO)
                .toList();
    }

    @Override
    public Page<HechoOutputDTO> getMisHechos(UUID contribuyenteId,int page,int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<Hecho> hechos = hechoRepository.findHechosByContribuyenteId(contribuyenteId,pageable);
        return hechos.map(HechoOutputDTO::fromEntity);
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
