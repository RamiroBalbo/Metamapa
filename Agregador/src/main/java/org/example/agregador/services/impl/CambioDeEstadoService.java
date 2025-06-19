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
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));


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
    public CambioDeEstadoOutputDTO revisarCambio(UUID solicitudId) {

        CambioDeEstadoDeSolicitud cambio = cambioDeEstadoRepository.findById(solicitudId)
                .orElseThrow(() -> new RuntimeException("Cambio de estado no encontrado"));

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
