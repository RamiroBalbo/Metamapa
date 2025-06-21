package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Solicitud;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface ISolicitudRepository extends CrudRepository<Solicitud, UUID> {
    List<Solicitud> getSolicitudBySolicitudId(UUID solicitudId);
}
