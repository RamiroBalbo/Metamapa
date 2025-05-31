package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.CambioDeEstadoDeSolicitud;
import org.example.agregador.models.entities.Personas.Contribuyente;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface IContribuyenteRepository extends CrudRepository<Contribuyente, UUID> {
}
