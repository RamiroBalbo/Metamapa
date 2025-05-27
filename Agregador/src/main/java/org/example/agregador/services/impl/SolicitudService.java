package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.SolicitudDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Contribuyente;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.entities.spam.SpamDetector;
import org.example.agregador.models.repositories.IContribuyenteRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.ISolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SolicitudService implements ISolicitudService {

    @Autowired
    private ISolicitudRepository solicitudRepository;
    @Autowired
    private IContribuyenteRepository contribuyenteRepository;
    @Autowired

    private IHechoRepository hechoRepository;

    @Override
    public void cargarDenuncia(SolicitudDTO solicitudDTO) throws Exception {

        Solicitud solicitud = this.Solicitud(solicitudDTO);

        if (solicitud.descripcionValida()){
            throw new Exception("La descripción no es válida");
        }

        if (SpamDetector.esSpam(solicitud.getDescripcion())) {
            throw new Exception("La solicitud es spam");
        };

        //TODO: convertir a outputDTO
        solicitudRepository.save(solicitud);
    }

    @Override
    public void cargarSolicitudSpam(SolicitudDTO solicitud) {

    }

    private Solicitud Solicitud(SolicitudDTO solicitudDTO) {

        Hecho hecho = hechoRepository.findById(solicitudDTO.getHechoId());
        Contribuyente contribuyente = contribuyenteRepository.findById(solicitudDTO.getContribuyenteId());

        return new Solicitud(hecho, solicitudDTO.getDescripcion(), contribuyente);
    }

}