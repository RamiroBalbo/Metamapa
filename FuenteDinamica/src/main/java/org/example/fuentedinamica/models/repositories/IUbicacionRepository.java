package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.ubicacion.Provincia;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IUbicacionRepository extends JpaRepository <Ubicacion, UUID> {
}
