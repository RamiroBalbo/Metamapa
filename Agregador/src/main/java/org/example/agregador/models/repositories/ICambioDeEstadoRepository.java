package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

@Repository
public interface ICambioDeEstadoRepository extends JpaRepository<CambioDeEstadoDeSolicitud, UUID>{

    void deleteAllBySolicitud(Solicitud solicitud);
}
