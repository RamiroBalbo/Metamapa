package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Persona;
import org.example.agregador.models.entities.Personas.Rol;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.repositories.IContribuyenteRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.ISolicitudService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Import(ModelMapperConfig.class)

@Service
public class SolicitudService implements ISolicitudService {

    @Autowired
    private ISolicitudRepository solicitudRepository;
    @Autowired
    private IContribuyenteRepository contribuyenteRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void cargarDenuncia(SolicitudInputDTO solicitudDTO) throws Exception {

        Hecho hecho = hechoRepository.findById(solicitudDTO.getHechoId())
                .orElseThrow(() -> new NotFoundException("No se encontró la solicitud con ID: " + solicitudDTO.getHechoId()));
        Persona denuncianteAnonimo = Persona.builder()
                .nombre("Anónimo")
                .rol(Rol.CONTRIBUYENTE_ANONIMO)
                .build();

        Solicitud solicitud = new Solicitud(hecho, solicitudDTO.getDescripcion(), denuncianteAnonimo);

        if (!solicitud.descripcionValida()) {       //TODO: Hacer esto en el front
            throw new ValidationException("La descripción de la solicitud no es válida");
        }

        solicitudRepository.save(solicitud);
    }

    public SolicitudOutputDTO getSolicitud(UUID denunciaID){

        Solicitud solicitud = solicitudRepository.findById(denunciaID)
                .orElseThrow(() -> new NotFoundException("No se encontró la solicitud con ID: " + denunciaID));

        return modelMapper.map(solicitud, SolicitudOutputDTO.class);
    }

    public List<SolicitudOutputDTO> solicitudesEstado(Estado estado){
        List<Solicitud> solicitudes = solicitudRepository.findAllByEstado(estado);
        return solicitudes.stream()
                .map(s -> {
                    SolicitudOutputDTO dto = new SolicitudOutputDTO();
                    dto.setSolicitudId(s.getSolicitudId());
                    dto.setDescripcion(s.getDescripcion());
                    dto.setEstado(s.getEstado());
                    dto.setFechaResolucion(s.getFechaResolucion());
                    dto.setHechoId(s.getHecho() != null ? s.getHecho().getId() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SolicitudOutputDTO> getAllSolicitudes(){
        List<Solicitud> solicitudes = solicitudRepository.findAll();
        List<SolicitudOutputDTO> aDevolver = new ArrayList<>();
        solicitudes.forEach(solicitud -> aDevolver.add(modelMapper.map(solicitud, SolicitudOutputDTO.class)));
        return aDevolver;
    }

    @Override
    public void realizarCambioSobreSolicitud(UUID solicitudId, Estado dto){
        Solicitud solicitud = solicitudRepository.findById(solicitudId).orElseThrow();
        solicitud.setEstado(dto);
        solicitudRepository.saveAndFlush(solicitud);
    }

}