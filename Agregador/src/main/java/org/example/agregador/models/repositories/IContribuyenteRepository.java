package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.Personas.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface IContribuyenteRepository extends JpaRepository<Persona, UUID> {
    Persona findByNombreUsuario(String nombreUsuario);
}
