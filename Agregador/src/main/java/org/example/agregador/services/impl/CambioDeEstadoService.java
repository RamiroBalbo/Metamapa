package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.repositories.ICambioDeEstadoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.ICambiosDeEstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class CambioDeEstadoService implements ICambiosDeEstadoService {

    @Autowired
    private ICambioDeEstadoRepository cambioDeEstadoRepository;
    @Autowired
    private ISolicitudRepository solicitudRepository;

    @Override
    public void realizarCambio(UUID solicitudId, CambioDeEstadoInputDTO cambioDTO) {

        Solicitud solicitud = solicitudRepository.findById(solicitudId);

        cambioDeEstadoRepository.save(CambioDeEstadoDeSolicitud(cambioDTO, solicitud));

        //TODO: modificar el hecho tambien
        
    }

    private CambioDeEstadoDeSolicitud CambioDeEstadoDeSolicitud(CambioDeEstadoInputDTO cambioDTO, Solicitud solicitud){


        CambioDeEstadoDeSolicitud cambio = new CambioDeEstadoDeSolicitud(cambioDTO.getEstado(), LocalDate.now(),
                cambioDTO.getAdministradorId(),solicitud,UUID.randomUUID());

    }

    @Override
    public CambioDeEstadoOutputDTO revisarCambio(UUID solicitudId) {

        CambioDeEstadoDeSolicitud cambio = solicitudRepository.findById(solicitudId).getRegistroDeCambio();

        return CambioDeEstadoOutputDTO(cambio);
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
