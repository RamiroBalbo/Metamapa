package org.example.agregador.services.impl;

import org.example.agregador.models.dtos.inputDTOs.SolicitudDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Contribuyente;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.entities.spam.DetectorSpam;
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

        Hecho hecho = hechoRepository.findById(solicitudDTO.getHechoId())
                .orElseThrow(() -> new Exception("Hecho no encontrado con id: " + solicitudDTO.getHechoId() +
                        "mientras se creaba una solicitud"));

        Contribuyente contribuyente = contribuyenteRepository.findById(solicitudDTO.getContribuyenteId())
                .orElseThrow(() -> new Exception("Contribuyente no encontrado con id: " + solicitudDTO.getContribuyenteId() +
                         "mientras se creaba una solicitud"));

        Solicitud solicitud = new Solicitud(hecho, solicitudDTO.getDescripcion(), contribuyente);

        if (!solicitud.descripcionValida()) {       //TODO: Hacer esto en el front
            throw new Exception("La descripción de la solicitud no es válida");
        }

        solicitudRepository.save(solicitud);
    }

}