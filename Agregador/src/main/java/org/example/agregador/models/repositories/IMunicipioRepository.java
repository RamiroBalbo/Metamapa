package org.example.agregador.models.repositories;

import org.example.agregador.models.entities.ubicacion.Municipio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IMunicipioRepository extends JpaRepository <Municipio, UUID> {
    boolean existsByNombre(String municipio);

    Municipio findByNombre(String nombre);

    Municipio findByNombreAndProvincia_Codprovincia(String municipio, UUID codprovincia);

    @Query("SELECT m.nombre FROM Municipio m WHERE m.provincia.nombre = :nombreProvincia ORDER BY m.nombre ASC")
    List<String> findNombresByProvinciaNombre(@Param("nombreProvincia") String nombreProvincia);
}
