package org.example.agregador.models.repositories.impl;

import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class SolicitudRepository implements ISolicitudRepository {

    private List<Solicitud> solicitudes;

    public SolicitudRepository() {solicitudes=new ArrayList<>();}

    @Override
    public void save(Solicitud solicitud) {
        this.solicitudes.add(solicitud);
    }

    public Solicitud findById(UUID id) {
        return this.solicitudes.stream().filter(solicitud -> solicitud.getSolicitudId().equals(id)).findFirst().orElse(null);
    }

    public void changeById(UUID id, Estado estado){
        this.findById(id).setEstado(estado);
    }
}
