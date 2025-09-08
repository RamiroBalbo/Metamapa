package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IUbicacionRepository extends JpaRepository <Ubicacion, UUID> {
}
