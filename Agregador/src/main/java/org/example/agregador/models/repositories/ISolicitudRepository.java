package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Solicitud;
import java.util.UUID;

public interface ISolicitudRepository {

    void save(Solicitud solicitud);
    Solicitud findById(UUID id);

}
