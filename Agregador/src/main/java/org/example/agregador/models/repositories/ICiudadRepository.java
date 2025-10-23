package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.ubicacion.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ICiudadRepository extends JpaRepository <Ciudad, UUID>{
    boolean existsByNombre(String nombre);

    Ciudad findByNombre(String nombre);

    Ciudad findByNombreAndMunicipio_Id(String ciudad, UUID municipioId);

    @Query("SELECT c.nombre FROM Ciudad c WHERE c.municipio.nombre = :nombreMunicipio ORDER BY c.nombre ASC")
    List<String> findNombresByMunicipioNombre(@Param("nombreMunicipio") String nombreMunicipio);
}
