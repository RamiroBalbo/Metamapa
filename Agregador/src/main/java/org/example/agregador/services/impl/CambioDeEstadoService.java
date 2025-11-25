package org.example.agregador.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.agregador.models.dtos.inputDTOs.CambioDeEstadoInputDTO;
import org.example.agregador.models.dtos.outputDTOs.CambioDeEstadoOutputDTO;
import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Solicitud;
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

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Import(ModelMapperConfig.class)

@Slf4j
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
    public void realizarCambio(CambioDeEstadoInputDTO cambioDTO) {
        log.info("Iniciando cambio de estado para Solicitud ID: {} a estado: {}",
                cambioDTO.getSolicitudId(), cambioDTO.getEstado());

        Solicitud solicitud = solicitudRepository.findById(cambioDTO.getSolicitudId())
                .orElseThrow(() -> {
                    log.error("Solicitud ID: {} no encontrada para realizar cambio de estado.", cambioDTO.getSolicitudId());
                    return new NotFoundException("No se encontró la solicitud con ID: " + cambioDTO.getSolicitudId());
                });

        // 1. Actualizar estado y fecha de resolución en Solicitud
        solicitud.setEstado(cambioDTO.getEstado());
        solicitud.setFechaResolucion(ZonedDateTime.now(ZoneId.of("UTC")));
        solicitudRepository.save(solicitud);
        log.debug("Solicitud ID: {} actualizada a estado: {}", solicitud.getSolicitudId(), solicitud.getEstado());


        // 2. Guardar el registro de CambioDeEstado
        CambioDeEstadoDeSolicitud cambio = modelMapper.map(cambioDTO, CambioDeEstadoDeSolicitud.class);
        cambioDeEstadoRepository.save(cambio);
        log.info("Registro de cambio de estado (ID: {}) guardado exitosamente.", cambio.getId());

        // 3. Acción post-cambio si el estado es Aceptada
        if (cambioDTO.getEstado().equals(Estado.Aceptada)) {
            Hecho hecho = solicitud.getHecho();
            log.debug("Estado 'Aceptada' detectado. Marcando Hecho ID: {} como denunciado.", hecho.getId());

            hecho.setHechoDenunciado(true);
            hechoRepository.save(hecho);
            log.info("Hecho ID: {} marcado como denunciado.", hecho.getId());
        }
        log.info("Cambio de estado completado para Solicitud ID: {}.", solicitud.getSolicitudId());
    }

    @Override
    public CambioDeEstadoOutputDTO revisarCambio(UUID cambioDeEstadoId) {
        log.info("Buscando registro de cambio de estado ID: {}", cambioDeEstadoId);

        CambioDeEstadoDeSolicitud cambio = cambioDeEstadoRepository.findById(cambioDeEstadoId)
                .orElseThrow(() -> {
                    log.warn("Registro de cambio de estado ID: {} no encontrado.", cambioDeEstadoId);
                    return new NotFoundException("No se encontró el cambio de estado con ID: " + cambioDeEstadoId);
                });

        CambioDeEstadoOutputDTO dto = modelMapper.map(cambio, CambioDeEstadoOutputDTO.class);
        log.info("Registro de cambio de estado ID: {} encontrado y mapeado.", cambioDeEstadoId);
        return dto;
    }
}