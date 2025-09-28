package org.example.fuentedinamica.models.repositories;

import org.example.fuentedinamica.models.entities.ubicacion.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ICiudadRepository extends JpaRepository <Ciudad, UUID>{
    boolean existsByNombre(String nombre);

    Ciudad findByNombre(String nombre);

    Ciudad findByNombreAndMunicipio_Id(String ciudad, UUID id);
}
