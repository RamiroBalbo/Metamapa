package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.ubicacion.Municipio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IMunicipioRepository extends JpaRepository <Municipio, UUID> {
    boolean existsByNombre(String municipio);

    Municipio findByNombre(String nombre);

    Municipio findByNombreAndProvincia_Codprovincia(String municipio, UUID codprovincia);
}
