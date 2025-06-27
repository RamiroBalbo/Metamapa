package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.entities.spam.DetectorSpam;
import org.example.agregador.models.repositories.ICambioDeEstadoRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Import(ModelMapperConfig.class)

@Service
public class CambioDeEstadoService implements ICambiosDeEstadoService {

    @Autowired
    private ICambioDeEstadoRepository cambioDeEstadoRepository;
    @Autowired
    private ISolicitudRepository solicitudRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    // Realiza el cambio de estado de una solicitud
    public void realizarCambio(CambioDeEstadoInputDTO cambioDTO) {


        Solicitud solicitud = solicitudRepository.findById(cambioDTO.getSolicitudId())
                .orElseThrow(() -> new NotFoundException("No se encontró la solicitud con ID: " + cambioDTO.getSolicitudId()));


        solicitud.setEstado(cambioDTO.getEstado());
        solicitud.setFechaResolucion(LocalDate.now());
        solicitudRepository.save(solicitud);

        CambioDeEstadoDeSolicitud cambio = modelMapper.map(cambioDTO, CambioDeEstadoDeSolicitud.class);

        cambioDeEstadoRepository.save(cambio);

        if (cambioDTO.getEstado().equals(Estado.Spam)) {
            DetectorSpam.agregarSolicitudSpam(solicitud.getDescripcion());
        }

        if (cambioDTO.getEstado().equals(Estado.Aceptada)) {
            Hecho hecho = solicitud.getHecho();
            hecho.setHechoDenunciado(true);
            hechoRepository.save(hecho);
        }
    }

    @Override
    public CambioDeEstadoOutputDTO revisarCambio(UUID cambioDeEstadoId) {

        CambioDeEstadoDeSolicitud cambio = cambioDeEstadoRepository.findById(cambioDeEstadoId)
                .orElseThrow(() -> new NotFoundException("No se encontró el cambio de estado con ID: " + cambioDeEstadoId));

        return modelMapper.map(cambio, CambioDeEstadoOutputDTO.class);
    }
}
