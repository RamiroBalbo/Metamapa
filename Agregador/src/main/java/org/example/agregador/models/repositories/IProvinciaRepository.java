package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.ubicacion.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IProvinciaRepository extends JpaRepository<Provincia, UUID> {
    Provincia findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
