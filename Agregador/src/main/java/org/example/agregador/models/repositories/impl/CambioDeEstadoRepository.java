package org.example.agregador.models.repositories.impl;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.repositories.ICambioDeEstadoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class CambioDeEstadoRepository implements ICambioDeEstadoRepository {
    private List<CambioDeEstadoDeSolicitud> cambiosDeEstado;

    @Override
    public void save(CambioDeEstadoDeSolicitud cambioDeEstadoDeSolicitud){
        this.cambiosDeEstado.add(cambioDeEstadoDeSolicitud);
    }

    @Override
    public CambioDeEstadoDeSolicitud findById(UUID id) {
        return this.cambiosDeEstado.stream().filter(cambio -> cambio.getCambioId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public CambioDeEstadoDeSolicitud findBySolicitudId(UUID id){
        return this.cambiosDeEstado.stream().filter(cambio -> cambio.getSolicitud().getSolicitudId()
                .equals(id)).findFirst().orElse(null);
    }

    public void CambioDeEstadoDeSolicitud() {this.cambiosDeEstado = new ArrayList<>();}
}
