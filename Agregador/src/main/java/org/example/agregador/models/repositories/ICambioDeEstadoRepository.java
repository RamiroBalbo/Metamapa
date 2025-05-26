package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ICambioDeEstadoRepository {

    void save(CambioDeEstadoDeSolicitud cambioDeEstadoDeSolicitud);
    CambioDeEstadoDeSolicitud findById(UUID id);
    CambioDeEstadoDeSolicitud findBySolicitudId(UUID id);


}
