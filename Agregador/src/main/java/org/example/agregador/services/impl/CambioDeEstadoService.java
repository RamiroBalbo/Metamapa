package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.entities.spam.SpamDetector;
import org.example.agregador.models.repositories.ICambioDeEstadoRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.example.agregador.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class CambioDeEstadoService implements ICambiosDeEstadoService {

    @Autowired
    private ICambioDeEstadoRepository cambioDeEstadoRepository;
    @Autowired
    private ISolicitudRepository solicitudRepository;
    @Autowired
    private IHechoRepository hechoRepository;

    @Override
    public void realizarCambio(CambioDeEstadoInputDTO cambioDTO) {

        solicitudRepository.changeById(cambioDTO.getSolicitudId(),cambioDTO.getEstado());

        Solicitud solicitud = solicitudRepository.findById(cambioDTO.getSolicitudId());
        cambioDeEstadoRepository.save(CambioDeEstadoDeSolicitud(cambioDTO, solicitud));

        // El administrador puede considerar solicitudes como spam
        if (cambioDTO.getEstado().equals(Estado.Spam)){
            SpamDetector.agregarSolicitudSpam(solicitud.getDescripcion());
        }

        if (cambioDTO.getEstado().equals(Estado.Aceptada)){
            hechoRepository.changeEstadoDenuncia(solicitud.getHecho().getId(), true);
        }

    }

    private CambioDeEstadoDeSolicitud CambioDeEstadoDeSolicitud(CambioDeEstadoInputDTO cambioDTO, Solicitud solicitud){

        return new CambioDeEstadoDeSolicitud(cambioDTO.getEstado(), LocalDate.now(), cambioDTO.getAdministradorId()
                , solicitud,UUID.randomUUID());
    }

    @Override
    public CambioDeEstadoOutputDTO revisarCambio(UUID solicitudId) {

        return CambioDeEstadoOutputDTO(cambioDeEstadoRepository.findBySolicitudId(solicitudId));
    }

    private CambioDeEstadoOutputDTO CambioDeEstadoOutputDTO(CambioDeEstadoDeSolicitud cambio){
        CambioDeEstadoOutputDTO cambioDTO = new CambioDeEstadoOutputDTO();

        cambioDTO.setEstadoActual(cambio.getEstadoActual());
        cambioDTO.setFechaResolucion(cambio.getFechaResolucion());
        cambioDTO.setAdministradorId(cambio.getAdministradorId());
        cambioDTO.setSolicitudId(cambio.getSolicitud().getSolicitudId());

        return cambioDTO;
    }
}
